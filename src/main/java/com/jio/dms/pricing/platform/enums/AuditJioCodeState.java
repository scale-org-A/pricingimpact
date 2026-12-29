package com.jio.dms.pricing.platform.enums;

public enum AuditJioCodeState {
    UnableToPushtoKafka,
    PushedToKafka,
    ProductNotFound,
    ProductPriceNotFound,
    PromotionalTradeDiscountNotFound,
    Processed,
    NotProcessed
}
