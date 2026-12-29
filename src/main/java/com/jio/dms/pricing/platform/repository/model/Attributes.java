package com.jio.dms.pricing.platform.repository.model;

import java.io.Serializable;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Attributes implements Serializable {
  Set<String> states;
}
