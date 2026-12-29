package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.BrandMappingRedis;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BrandMappingRedisRepository extends CrudRepository<BrandMappingRedis, String> {
//@Autowired
//  private RedisTemplate<String, BrandMapping> pricingBrandRedisTemplate;
//  public BrandMappingRedisRepository(RedisTemplate<String, BrandMapping> pricingBrandRedisTemplate) {
//    this.pricingBrandRedisTemplate = pricingBrandRedisTemplate;
//  }
//  public BrandMapping findByBrandUID(String brandUID) {
//    return null;
//  }
//
//  public BrandMapping findByBrandName(String brandName) throws JsonProcessingException {
////    ObjectMapper mapper = CommonUtil.getObjectMapper();
////    return mapper.readValue((String) pricingBrandRedisTemplate.opsForHash().get("brand_mappings", brandName), BrandMapping.class);
//    return null;
//  }
//  public BrandMapping save(BrandMapping brandMapping) throws JsonProcessingException {
//    ObjectMapper mapper = CommonUtil.getObjectMapper();
//    pricingBrandRedisTemplate.opsForHash().put("brand_mappings", brandMapping.getBrandName(), mapper.writeValueAsString(brandMapping));
//    return brandMapping;
//  }
//
//  public void delete(BrandMapping brandMapping) {
//    pricingBrandRedisTemplate.opsForHash().delete("brand_mappings", brandMapping.getBrandName());
//  }
//
//  public void deleteAll() {
//    pricingBrandRedisTemplate.delete("brand_mappings");
//  }
  BrandMappingRedis findByBrandUID(String brandUID);
  BrandMappingRedis findByBrandName(String brandName);
}
