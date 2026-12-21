package com.hmg.notification.base.domain.admin.config;

import static com.hmg.notification.infra.datasource.rdbms.TransactionRoutingDataSourceConfig.ADMIN_ENTITY_MANAGER_FACTORY;
import static com.hmg.notification.infra.datasource.rdbms.TransactionRoutingDataSourceConfig.ADMIN_TRANSACTION_MANAGER;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(
    basePackages = {
        "com.hmg.notification.base.domain.admin.applications",
        "com.hmg.notification.base.domain.admin.product",
        "com.hmg.notification.base.domain.admin.billings",
        "com.hmg.notification.base.domain.admin.resource.sector",
        "com.hmg.notification.base.domain.admin.resource.owner",
        "com.hmg.notification.base.domain.admin.queue",
        "com.hmg.notification.base.domain.admin.payer",
    },
    entityManagerFactoryRef = ADMIN_ENTITY_MANAGER_FACTORY,
    transactionManagerRef = ADMIN_TRANSACTION_MANAGER)
public class AdminDataSourceConfig {

}
