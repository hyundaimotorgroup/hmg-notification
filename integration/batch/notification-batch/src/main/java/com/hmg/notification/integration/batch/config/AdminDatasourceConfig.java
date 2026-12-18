package com.hmg.notification.integration.batch.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

@Configuration(proxyBeanMethods = false)
public class AdminDatasourceConfig {

    private static final String ADMIN_DATASOURCE = "adminDataSource";
    private static final String ADMIN_ENTITY_MANAGER_FACTORY = "adminEntityManagerFactory";
    private static final String ADMIN_TRANSACTION_MANAGER = "adminTransactionManager";

    @Bean
    @ConfigurationProperties("spring.datasource.admin")
    public DataSourceProperties adminDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(ADMIN_DATASOURCE)
    @ConfigurationProperties(prefix = "spring.datasource.admin.hikari")
    public HikariDataSource adminDataSource(
            @Qualifier("adminDataSourceProperties") DataSourceProperties adminDataSourceProperties) {
        HikariDataSource dataSource = adminDataSourceProperties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
        dataSource.setPoolName(adminDataSourceProperties.getName());
        return dataSource;
    }

    @Bean(ADMIN_ENTITY_MANAGER_FACTORY)
    public LocalContainerEntityManagerFactoryBean adminEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier(ADMIN_DATASOURCE) HikariDataSource adminDataSource) {
        return builder.dataSource(adminDataSource)
                .packages("com.hmg.notification.base.domain.admin")
                .build();
    }

    @Bean(ADMIN_TRANSACTION_MANAGER)
    public JpaTransactionManager adminTransactionManager(
            @Qualifier(ADMIN_ENTITY_MANAGER_FACTORY) EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
