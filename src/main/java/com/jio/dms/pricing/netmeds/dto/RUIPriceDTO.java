package com.jio.dms.pricing.netmeds.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
@AllArgsConstructor
public class RUIPriceDTO {
	private String branchCode;
	private String itemId;
	private String batchId;
	private String expiryDate;
	private Double mrpRate;
	private Double ptr;
	private Double currentQty;
	private String lastPurchaseCost;
	private String lastUpdateDate;
	private String lastPurchaseDate;
	private String barCode;
	private Double averageCost;
	private String b2bGmFlag;


}
