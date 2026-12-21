package com.hmg.notification.integration.batch.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.batch.jdbc.autoconfigure.BatchDataSource;
import org.springframework.boot.quartz.autoconfigure.QuartzDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({BatchDatasourceConfig.BatchDataSourceProperties.class})
public class BatchDatasourceConfig {

    public static final String BATCH_DATASOURCE = "batchDataSource";
    public static final String BATCH_TRANSACTION_MANAGER = "batchTransactionManager";

    @ConfigurationProperties(prefix = "spring.datasource.batch")
    public static class BatchDataSourceProperties extends HikariConfig {
    }

    @BatchDataSource
    @QuartzDataSource
    @Bean(BATCH_DATASOURCE)
    public DataSource batchDataSource(BatchDataSourceProperties properties) {
        return new HikariDataSource(properties);
    }

    @Bean(BATCH_TRANSACTION_MANAGER)
    public PlatformTransactionManager batchTransactionManager(@Qualifier(BATCH_DATASOURCE) DataSource batchDataSource) {
        return new JdbcTransactionManager(batchDataSource);
    }
}
