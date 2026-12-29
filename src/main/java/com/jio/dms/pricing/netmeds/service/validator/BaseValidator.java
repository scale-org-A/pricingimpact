package com.jio.dms.pricing.netmeds.service.validator;

public interface BaseValidator<T, V> {

  V validate(T data);
}
