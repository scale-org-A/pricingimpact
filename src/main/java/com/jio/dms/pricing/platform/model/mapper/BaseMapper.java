package com.jio.dms.pricing.platform.model.mapper;

public interface BaseMapper<T, V> {
  V mapTo(T data);

  T mapFrom(V data);
}
