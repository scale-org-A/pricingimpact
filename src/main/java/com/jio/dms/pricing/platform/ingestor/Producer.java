package com.jio.dms.pricing.platform.ingestor;

public interface Producer <T,V>{
	void sendMessage(V data, String coRelationId);
}
