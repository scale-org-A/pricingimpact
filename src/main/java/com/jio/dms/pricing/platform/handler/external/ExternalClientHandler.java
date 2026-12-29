package com.jio.dms.pricing.platform.handler.external;

public interface ExternalClientHandler<T, V> {
  V call(T data);
  V getDetails(T data);
}
