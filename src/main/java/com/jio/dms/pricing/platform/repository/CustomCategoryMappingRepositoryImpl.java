package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.model.mapper.CategoryMappingMongoToRedisMapper;
import com.jio.dms.pricing.platform.repository.model.CategoryMapping;
import com.jio.dms.pricing.platform.repository.model.CategoryMappingRedis;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@Slf4j
public class CustomCategoryMappingRepositoryImpl implements CustomCategoryMappingRepository<CategoryMapping>{
	@Autowired
	private CategoryMappingMongoRepository mongoRepository;
	@Autowired
	private CategoryMappingRedisRepository redisRepository;
	@Autowired
	private CategoryMappingMongoToRedisMapper<CategoryMapping, CategoryMappingRedis> mapper;

	private static final Logger logger = LoggerFactory.getLogger(CustomCategoryMappingRepositoryImpl.class.getName());

	@Override
	public Optional<CategoryMapping> findByL3CategorySlug(String l3Category) {
		Optional<CategoryMapping> categoryMapping = Optional.ofNullable(mapper.mapFrom(redisRepository.findByL3CategorySlug(l3Category)));
		if(categoryMapping.isEmpty()){
			List<CategoryMapping> categoryMappingFromDb = mongoRepository.findByL3CategorySlug(l3Category);
			if(categoryMappingFromDb.size()>0){
				try{
					redisRepository.save(mapper.mapTo(categoryMapping.get()));
				}catch(Exception e){
					logger.atError()
							.log("categeoryMapping", categoryMapping.get(), e);
				}
			}
			return Optional.ofNullable(categoryMappingFromDb.get(0));
		}
		return categoryMapping;
	}

	@Override
	public Optional<CategoryMapping> findByL2CategorySlug(String l2) {
		Optional<CategoryMapping> categoryMapping = Optional.ofNullable(mapper.mapFrom(redisRepository.findByL2CategorySlug(l2)));
		if(categoryMapping.isEmpty()){
			List<CategoryMapping> categoryMappingFromDb = mongoRepository.findByL2CategorySlug(l2);
			if(categoryMappingFromDb.size()>0){
				try{
					redisRepository.save(mapper.mapTo(categoryMapping.get()));
				}catch(Exception e){
					logger.atError()
							.addKeyValue("categoryMapping", categoryMapping.get())
							.log("Cound not save data to redis", e);
				}
			}
			return Optional.ofNullable(categoryMappingFromDb.get(0));
		}
		return categoryMapping;
	}

	@Override
	public Optional<CategoryMapping> findByL1CategorySlug(String l1) {
		Optional<CategoryMapping> categoryMapping = Optional.ofNullable(mapper.mapFrom(redisRepository.findByL1CategorySlug(l1)));
		if(categoryMapping.isEmpty()){
			List<CategoryMapping> categoryMappingFromDb = mongoRepository.findByL1CategorySlug(l1);
			if(categoryMappingFromDb.size()>0){
				try{
					for(CategoryMapping c : categoryMappingFromDb)
						redisRepository.save(mapper.mapTo(c));
				}catch(Exception e){
					logger.atError().addKeyValue("categoryMapping", categoryMapping.get())
					.log("Could not save data to redis", e);
				}
				return Optional.ofNullable(categoryMappingFromDb.get(0));
			}
		}
		return categoryMapping;
	}

	@Override
	public Optional<CategoryMapping> findByDepartmentAndL1CategorySlugAndL2CategorySlugAndL3CategorySlug(String dept, String l1, String l2, String l3) {
		Optional<CategoryMapping> categoryMapping = Optional.ofNullable(mapper.mapFrom(redisRepository.findByDepartmentAndL1CategorySlugAndL2CategorySlugAndL3CategorySlug(dept, l1, l2, l3)));
		if(categoryMapping.isEmpty()){
			categoryMapping = mongoRepository.findByDepartmentAndL1CategorySlugAndL2CategorySlugAndL3CategorySlug(dept, l1, l2, l3);
			if(categoryMapping.isPresent()){
				try{
					redisRepository.save(mapper.mapTo(categoryMapping.get()));
				}catch(Exception e){
					logger.atError()
							.addKeyValue("categoryMapping", categoryMapping.get())
							.log("Could not save data to redis", e);
				}
			}
		}
		return categoryMapping;
	}

	@Override
	public Optional<CategoryMapping> findByL3CategorySlugAndDepartment(String l3Slug, String department) {
		Optional<CategoryMapping> categoryMapping = Optional.ofNullable(mapper.mapFrom(redisRepository.findByL3CategorySlugAndDepartment(l3Slug,department)));
		if(categoryMapping.isEmpty()){
			categoryMapping = mongoRepository.findByL3CategorySlugAndDepartment(l3Slug,department);
			if(categoryMapping.isPresent()){
				try{
					redisRepository.save(mapper.mapTo(categoryMapping.get()));
				}catch(Exception e){
					logger.atError()
							.addKeyValue("categoryMapping", categoryMapping.get())
							.log("Could not save data to redis", e);
				}
			}
		}
		return categoryMapping;
	}

	@Override
	public List<CategoryMapping> findAll() {
		return mongoRepository.findAll();
	}

	@Override
	public void deleteAll() {
		mongoRepository.deleteAll();
		redisRepository.deleteAll();

	}

	@Override
	public void save(CategoryMapping data) {
		mongoRepository.save(data);
		redisRepository.save(mapper.mapTo(data));

	}

	@Override
	public void saveAll(Set<CategoryMapping> list) {
		for(CategoryMapping cm: list){
			save(cm);
		}

	}
}
