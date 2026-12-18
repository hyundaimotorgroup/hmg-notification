package com.hmg.notification.integration.batch.config;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class RegionalRoutingDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {
        Region region = RegionContextHolder.getRegion();
        boolean readOnly = TransactionSynchronizationManager.isCurrentTransactionReadOnly();
        return region.getKey() + ":" + (readOnly ? "REPLICA" : "PRIMARY");
    }
}
