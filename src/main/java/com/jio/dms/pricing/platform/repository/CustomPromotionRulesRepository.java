package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.PromotionRules;

import java.util.List;

public interface CustomPromotionRulesRepository {
  List<PromotionRules> findRulesGroupedByValues(boolean active);
}
