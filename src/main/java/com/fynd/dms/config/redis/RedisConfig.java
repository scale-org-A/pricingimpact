package com.fynd.dms.config.redis;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import javax.annotation.PreDestroy;

import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

@Configuration
public class RedisConfig {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  @Autowired RedisProperties redisProperties;

  JedisPool jedisPool;

  @Value("${spring.redis.ssl:false}")
  boolean isSSLEnabled;

  @Value("${redis.host}")
  String redisHost;

  @Bean(name = "redis-pool")
  public JedisPool getJedis() throws URISyntaxException {
    logger.atInfo().addKeyValue("redisUri", redisProperties.getUri())
        .log("Creating JEDIS pool connection on host");
    JedisPoolConfig poolConfig = new JedisPoolConfig();
    poolConfig.setMaxTotal(redisProperties.getMaxTotal());
    poolConfig.setMaxIdle(redisProperties.getMaxIdle());
    poolConfig.setMinIdle(redisProperties.getMinIdle());
    poolConfig.setTestOnBorrow(true);
    poolConfig.setTestOnReturn(true);
    poolConfig.setTestWhileIdle(true);
    poolConfig.setMinEvictableIdleTimeMillis(
        Duration.ofSeconds(redisProperties.getIdleTime()).toMillis());
    poolConfig.setTimeBetweenEvictionRunsMillis(
        Duration.ofSeconds(redisProperties.getEviction()).toMillis());
    poolConfig.setNumTestsPerEvictionRun(redisProperties.getTests());
    poolConfig.setBlockWhenExhausted(true);
    URI redisUri = new URI(redisProperties.getUri());
    if (isSSLEnabled) {
      jedisPool = new JedisPool(poolConfig, redisUri.getHost(), redisUri.getPort(), true);
    } else {
      jedisPool = new JedisPool(poolConfig, redisUri);
    }
    return jedisPool;
  }

  /*  @Bean
  JedisConnectionFactory jedisConnectionFactory() {
    JedisConnectionFactory jedisConnectionFactory = new JedisConnectionFactory();
    jedisConnectionFactory.setHostName("localhost");
    jedisConnectionFactory.setPort(6379);
    return jedisConnectionFactory;
  }*/

  @Bean
  @Primary
  public RedisConnectionFactory redisConnectionFactory() {
    RedisStandaloneConfiguration redisStandaloneConfiguration =
        new RedisStandaloneConfiguration(redisHost, 6379);
    return new LettuceConnectionFactory(redisStandaloneConfiguration);
  }

  @Bean
  public RedisTemplate<String, Object> objectRedisTemplate() {
    RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();

    redisTemplate.setKeySerializer(new StringRedisSerializer());
    redisTemplate.setHashKeySerializer(new StringRedisSerializer());
    redisTemplate.setHashValueSerializer(new StringRedisSerializer());

    redisTemplate.setConnectionFactory(redisConnectionFactory());
    return redisTemplate;
  }

  @Bean
  public RedisTemplate<String, Integer> integerRedisTemplate() {
    RedisTemplate<String, Integer> redisTemplate = new RedisTemplate<>();

    redisTemplate.setKeySerializer(new StringRedisSerializer());

    redisTemplate.setConnectionFactory(redisConnectionFactory());
    return redisTemplate;
  }

  @Bean
  public HashOperations<String, Object, Object> hashOperations(RedisTemplate<String, Object> redisTemplate) {
    return redisTemplate.opsForHash();
  }

  @Bean
  public Gson gson() {
    return new Gson(); // You can customize Gson creation if needed
  }

  @PreDestroy
  public void destroy() {
    logger.atInfo().log("Closing the jedis pool connection");
    if (jedisPool != null) jedisPool.close();
    jedisPool = null;
  }
}
