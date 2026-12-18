package com.hmg.notification.infra.datasource.rdbms;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
public class TransactionRoutingDataSource extends AbstractRoutingDataSource {

  @Override
  protected Object determineCurrentLookupKey() {
    final var transactionName = TransactionSynchronizationManager.getCurrentTransactionName();
    if (StringUtils.equalsIgnoreCase(transactionName, "admin")) {
      return DataSourceType.ADMIN;
    }
    final var readOnly = TransactionSynchronizationManager.isCurrentTransactionReadOnly();
    log.debug("Current transaction name={}, readOnly={}", transactionName, readOnly);
    return readOnly ? DataSourceType.READ_ONLY : DataSourceType.READ_WRITE;
  }
}