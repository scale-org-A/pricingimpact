package com.fynd.dms;

import com.fynd.dms.constants.AppLaunchMode;
import com.fynd.dms.service.CronService;
import com.fynd.extension.model.Extension;
import com.fynd.extension.model.ExtensionCallback;
import com.fynd.extension.model.ExtensionProperties;
import com.fynd.extension.session.Session;
import com.fynd.extension.storage.RedisStorage;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.util.CommonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import redis.clients.jedis.JedisPool;

import java.util.concurrent.Executor;

@SpringBootApplication
@EnableMongoRepositories(basePackages = {"com.**"})
@EnableRedisRepositories(basePackages = {"com.**"})
@EnableMongoAuditing
@EnableAutoConfiguration
@EnableScheduling
@EnableAsync
@EnableFeignClients(basePackages = {"com.**"})
@ComponentScan(basePackages = {"com.fynd.**", "com.gofynd", "com.sdk.**", "com.jio.**"})
public class DmsApplication implements ApplicationRunner {

  private static final String REDIS_KEY = "ext_dms_pricing";
  private static final Logger logger = LoggerFactory.getLogger(DmsApplication.class.getName());
  @Autowired
  private static ProcessPriceProducer processPriceProducer;
  @Autowired
  ExtensionProperties extensionProperties;
  @Autowired
  @Qualifier("redis-pool")
  JedisPool jedis;
  ExtensionCallback callbacks = new ExtensionCallback((request) -> {
    Session fdkSession = (Session) request.getAttribute("session");
    logger.atInfo().log("In auth callback");
    return extensionProperties.getBaseUrl() + "/company/" + fdkSession.getCompanyId();
  }, (context) -> {
    logger.atInfo().log("In install callback");
    return extensionProperties.getBaseUrl();
  }, (fdkSession) -> {
    logger.atInfo().log("In uninstall callback");
    return extensionProperties.getBaseUrl();
  }, (context) -> {//auto-install
    logger.atInfo().log("In auto install callback");
    return extensionProperties.getBaseUrl();
  });
  @Autowired
  @Lazy
  private CronService cronService;

  public static void main(String[] args) {
    System.setProperty("spring.devtools.restart.enabled", "false");
    String appMode = System.getenv("MODE");

    if (CommonUtil.isNullOrBlank(appMode)) appMode = AppLaunchMode.SERVER.name();

    switch (AppLaunchMode.valueOf(appMode.toUpperCase())) {
      case SERVER, CRON -> SpringApplication.run(DmsApplication.class);
      case CONSUMER -> /*
        web(WebApplicationType.NONE)
        TODO: Disable http requests for consumers
        https://github.com/spring-projects/spring-boot/issues/12034
     */ new SpringApplicationBuilder(DmsApplicationConsumer.class)
//              .web(WebApplicationType.NONE)
        .run(args);
    }
  }

  @Bean
  @DependsOn({"redis-pool"})
  public com.fynd.extension.model.Extension getExtension() {
    Extension extension = new Extension();
    return extension.initialize(extensionProperties, new RedisStorage(jedis, REDIS_KEY), callbacks);
  }

  @Bean
  public Executor asyncExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(2);
    executor.setQueueCapacity(500);
    executor.setThreadNamePrefix("JDAsync-");
    executor.initialize();
    return executor;
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    String mode = System.getenv("MODE");
    if (!CommonUtil.isNullOrBlank(mode) && AppLaunchMode.CONSUMER.name().equalsIgnoreCase(mode)) return;

    String cronValue = System.getenv("CRON_TYPE");

    logger.atInfo().addKeyValue("cronjobKey", cronValue).log();

    cronService.runCron(cronValue);
  }
}
