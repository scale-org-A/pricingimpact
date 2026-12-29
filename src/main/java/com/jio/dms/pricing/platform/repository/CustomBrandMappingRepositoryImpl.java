package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.model.mapper.BrandMappingMongoToRedisMapper;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Slf4j
@Repository
public class CustomBrandMappingRepositoryImpl implements CustomBrandMappingRepository<BrandMapping>, CustomDataRepository<BrandMapping> {
	@Autowired
	private BrandMappingMongoRepository mongoRepository;
	@Autowired
	private BrandMappingRedisRepository redisRepository;
	@Autowired
	private BrandMappingMongoToRedisMapper mapper;
	@Override
	public Optional<BrandMapping> findByBrandName(String brandName){
//		try{
//			Optional<BrandMapping> brandMapping = Optional.ofNullable(mapper.mapFrom(redisRepository.findByBrandName(brandName)));
//			if (brandMapping.isEmpty()) {
//				brandMapping = mongoRepository.findByBrandName(brandName);
//				try{
//					if(brandMapping.isPresent())
//						redisRepository.save(mapper.mapTo(brandMapping.get()));
//				}catch(Exception e){
//					log.error("Could not save data to redis: " + brandMapping.get(), e);
//				}
//			}
//			return brandMapping;
//		}catch (Exception e){
//			log.error("Could not fetch data from db for brandname: " + brandName, e);
//		}
//		return Optional.empty();

		return mongoRepository.findByBrandName(brandName);
	}
	@Override
	public Optional<BrandMapping> findByBrandUID(String brandUID){
//		Optional<BrandMapping> brandMapping = Optional.ofNullable(mapper.mapFrom(redisRepository.findByBrandUID(brandUID)));
//		if(brandMapping.isEmpty()){
//			brandMapping = mongoRepository.findByBrandUID(brandUID);
//			if(brandMapping.isPresent()){
//				try{
//					redisRepository.save(mapper.mapTo(brandMapping.get()));
//				}catch(Exception e){
//					log.error("Could not save data to redis: " + brandMapping.get(), e);
//				}
//			}
//		}
		return mongoRepository.findByBrandUID(brandUID);
	}

	@Override
	public void deleteAll(){
		mongoRepository.deleteAll();
		redisRepository.deleteAll();
	}
	@Override
	public void save(BrandMapping brandMapping) {
		mongoRepository.save(brandMapping);
		redisRepository.save(mapper.mapTo(brandMapping));

	}

	@Override
	public List<BrandMapping> findAll() {
		List<BrandMapping> list = mongoRepository.findAll();
		redisRepository.saveAll(list.stream().map(x -> mapper.mapTo(x)).toList());
		return list;
	}


}
