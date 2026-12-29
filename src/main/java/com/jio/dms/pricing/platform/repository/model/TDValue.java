package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.TDType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
public class TDValue implements Serializable {
	private Double value;
	private TDType type;
	private Set<String> states;

}