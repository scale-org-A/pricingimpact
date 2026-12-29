package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.CategoryMapping;

import java.util.List;

public interface CustomDataRepository<T>{
	void deleteAll();
	void save(T data);
	List<T> findAll();
}
