package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceRespDTO;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@Getter
@Setter
public class PricesResponseDTO {

    private String merchantId;
    private String message;
    private List<PriceInfoDTO> priceInfo;
    private List<DistSellingPriceRespDTO> distPriceInfo;
}
