package com.hmg.notification.integration.batch.config;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableBatchProcessing(
    transactionManagerRef = BatchDatasourceConfig.BATCH_TRANSACTION_MANAGER
)
public class BatchConfig {

}
