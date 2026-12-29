package com.jio.dms.pricing.platform.ingestor;

public interface Consumer<T, V> {
  T consume(V data);
}
