package com.jio.dms.pricing.ajio.model.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jio.dms.pricing.ajio.constant.CommonConstant;
import com.jio.dms.pricing.ajio.dispatcher.AjioFyndSearchDispatcher;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.model.mapper.BaseMapper;
import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class VMSPricingToSearchDTOMapper<A extends ProcessPriceDTO, B extends SearchDTO>
    implements BaseMapper<A, B> {

  private static final Logger logger = LoggerFactory.getLogger(AjioFyndSearchDispatcher.class.getName());
  private final PrecomputedDataRepository precomputedDataRepository;
  private final PackVariantRepository packVariantRepository;

  @Override
  public SearchDTO mapTo(ProcessPriceDTO data) {
    SearchDTO searchDTO;
    try {
      ObjectMapper mapper = CommonUtil.getObjectMapper();
      Map<String, Map<String, Object>> searchData = new HashMap<>();

      String jioCode = data.getJioCode();
      Optional<PrecomputedData> precomputedDataOptional =
          precomputedDataRepository.findFirstByJioCodeAndTenant(jioCode, Tenant.valueOf(data.getTenant()));
      Map<String, Object> jioCodeData = new HashMap<>();
      if (precomputedDataOptional.isPresent()) {
        PrecomputedData precomputedData = precomputedDataOptional.get();
        jioCodeData.put(
            CommonConstant.PRICE_FOR_JIOCODE,
            mapper.writeValueAsString(precomputedData.getData()));
      }
      searchData.put(jioCode, jioCodeData);

      searchDTO = SearchDTO.builder().jioCode(data.getJioCode()).data(searchData).build();
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
    return searchDTO;
  }

  @Override
  public ProcessPriceDTO mapFrom(SearchDTO data) {
    return null;
  }
}
