package com.jio.dms.pricing.platform.handler;

public interface BaseHandler<T, V> {

  V handle(T data);
}
