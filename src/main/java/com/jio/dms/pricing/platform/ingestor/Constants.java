package com.jio.dms.pricing.platform.ingestor;

import java.util.List;

public class Constants {
    public static final String FYND_CONSUMER = "FyndConsumer";
    public static final String PROCESS_PRICE_CONSUMER = "ProcessPriceConsumer";
    public static final String RULES_META_CONSUMER = "RulesMetaConsumer";
    public static final String HYBRIS_PRICE_CONSUMER = "HybrisPriceConsumer";
    public static final String AJIO_DIST_COHORT_CONSUMER = "AjioDistCohortConsumer";
    public static final String PROCESS_IMPACT_PRICE_CONSUMER = "ProcessImpactPriceConsumer";

    public static final List<String> CONSUMERS = List.of(new String[]{
            FYND_CONSUMER,
            PROCESS_PRICE_CONSUMER,
            RULES_META_CONSUMER,
            HYBRIS_PRICE_CONSUMER,
            AJIO_DIST_COHORT_CONSUMER,
            PROCESS_IMPACT_PRICE_CONSUMER
    });
}
