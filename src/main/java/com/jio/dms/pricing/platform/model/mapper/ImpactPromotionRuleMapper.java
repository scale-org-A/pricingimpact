package com.jio.dms.pricing.platform.model.mapper;

import com.jio.dms.pricing.platform.model.TemplateTagDTO;
import com.jio.dms.pricing.platform.repository.model.ImpactPromotionRules;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import com.jio.dms.pricing.platform.repository.model.TemplateTagMapping;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ImpactPromotionRuleMapper<A extends ImpactPromotionRules, B extends PromotionRules>
  implements BaseMapper<A, B> {
  @Override
  public B mapTo(A data) {
    PromotionRules promotionRules = PromotionRules.builder()
      .id(data.getId())
      .promotionType(data.getPromotionType())
      .userGroup(data.getUserGroup())
      .serviceabilityLevel(data.getServiceabilityLevel())
      .serviceabilityValue(data.getServiceabilityValue())
      .l1(data.getL1())
      .l2(data.getL2())
      .l3(data.getL3())
      .brand(data.getBrand())
      .style(data.getStyle())
      .retailerMargin(data.getRetailerMargin())
      .additionalScheme(data.getAdditionalScheme())
      .finalDistributorMargin(data.getFinalDistributorMargin())
      .startDate(data.getStartDate())
      .endDate(data.getEndDate())
      .updatedTime(data.getUpdatedTime())
      .absolutePrice(data.getAbsolutePrice())
      .value(data.getValue())
      .tenant(data.getTenant())
      .active(data.isActive())
      .articleId(data.getArticleId())
      .ruleCreatedBy(data.getRuleCreatedBy())
      .build();
    return (B) promotionRules;
  }

  @Override
  public A mapFrom(B data) {
    return null;
  }

  public List<B> mapToList(List<A> dataList) {
    return dataList.stream()
      .map(this::mapTo)
      .collect(Collectors.toList());
  }

  public List<A> mapFromList(List<B> dataList) {
    return dataList.stream()
      .map(this::mapFrom)
      .collect(Collectors.toList());
  }
}
