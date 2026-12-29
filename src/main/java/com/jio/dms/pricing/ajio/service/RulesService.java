package com.jio.dms.pricing.ajio.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.ApproveImpactPromotionRulesRequestDTO;
import com.jio.dms.pricing.platform.model.PricesRequestDTO;
import com.jio.dms.pricing.platform.model.PricesResponseDTO;
import com.jio.dms.pricing.platform.model.ResponseDTO;

public interface RulesService<A extends PricesRequestDTO, T extends PricesResponseDTO> {

  PricesResponseDTO getPrices(PricesRequestDTO dto) throws OperationFailedException;

  void processRulesAndRecompute() throws OperationFailedException;
  void processTDAndRecompute() throws OperationFailedException;

  ResponseDTO getDetails(String table, String filter);

  PricesResponseDTO getPricesV2(PricesRequestDTO build) throws OperationFailedException;

  ResponseDTO approveImpactPromotionRules(ApproveImpactPromotionRulesRequestDTO request) throws OperationFailedException;

}
