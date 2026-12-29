package com.jio.dms.pricing.ajio.util;

import com.jio.dms.pricing.platform.repository.model.DepartmentMapping;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DepartmentUtil {
  @Value("${pricing.departments.d2c-fashion}")
  private Integer d2cFashion;

  @Value("${pricing.departments.d2c-fashion-men}")
  private Integer d2cFashionMen;

  @Value("${pricing.departments.d2c-fashion-women}")
  private Integer d2cFashionWomen;

  @Value("${pricing.departments.d2c-fashion-boys}")
  private Integer d2cFashionBoys;

  @Value("${pricing.departments.d2c-fashion-girls}")
  private Integer d2cFashionGirls;

  @Value("${pricing.departments.d2c-fashion-infants}")
  private Integer d2cFashionInfants;

  public List<DepartmentMapping> mappings() {
    return List.of(
            DepartmentMapping.builder().departmentUID(d2cFashion).departmentName("D2C Fashion").departmentSlug("d2c-fashion").build(),
            DepartmentMapping.builder().departmentUID(d2cFashionMen).departmentName("D2C Fashion - Men").departmentSlug("d2c-fashion-men").build(),
            DepartmentMapping.builder().departmentUID(d2cFashionBoys).departmentName("D2C Fashion - Boys").departmentSlug("d2c-fashion-boys").build(),
            DepartmentMapping.builder().departmentUID(d2cFashionWomen).departmentName("D2C Fashion - Women").departmentSlug("d2c-fashion-women").build(),
            DepartmentMapping.builder().departmentUID(d2cFashionGirls).departmentName("D2C Fashion - Girls").departmentSlug("d2c-fashion-girls").build(),
            DepartmentMapping.builder().departmentUID(d2cFashionInfants).departmentName("D2C Fashion - Infants").departmentSlug("d2c-fashion-infants").build()
    );
  }
}
