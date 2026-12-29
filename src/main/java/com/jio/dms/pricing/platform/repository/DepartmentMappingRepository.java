package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.DepartmentMapping;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentMappingRepository extends CrudRepository<DepartmentMapping, String> {
  Optional<DepartmentMapping> findByDepartmentName(String departmentName);

  Optional<DepartmentMapping> findByDepartmentUID(Integer departmentUID);

  Optional<DepartmentMapping> findByDepartmentSlug(String department);
}
