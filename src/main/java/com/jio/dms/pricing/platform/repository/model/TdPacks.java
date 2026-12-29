package com.jio.dms.pricing.platform.repository.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Builder
public class TdPacks implements Serializable {
	private String packJioCode;
	private TradeDiscount tds;

}
