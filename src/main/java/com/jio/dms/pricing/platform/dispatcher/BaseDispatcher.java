package com.jio.dms.pricing.platform.dispatcher;

import com.jio.dms.pricing.platform.exception.OperationFailedException;

public interface BaseDispatcher<T, V> {

  V dispatch(T data) throws OperationFailedException;
}
