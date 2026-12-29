package com.jio.dms.pricing.platform.processor;

public interface Processor<T> {

  void process(T data);
}
