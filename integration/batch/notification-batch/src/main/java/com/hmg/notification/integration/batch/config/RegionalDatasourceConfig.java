package com.hmg.notification.integration.batch.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.orm.jpa.hibernate.SpringBeanContainer;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(RegionalDatasourceProperties.class)
public class RegionalDatasourceConfig {

    private static final String REGIONAL_DATASOURCES = "regionalDataSources";
    private static final String ROUTING_DATASOURCE = "routingDataSource";
    private static final String ROUTING_DATASOURCE_PROXY = "routingDataSourceProxy";
    private static final String ROUTING_ENTITY_MANAGER_FACTORY = "routingEntityManagerFactory";
    private static final String ROUTING_TRANSACTION_MANAGER = "routingTransactionManager";

    @Bean(REGIONAL_DATASOURCES)
    public Map<String, DataSource> regionalDataSources(RegionalDatasourceProperties props) {
        Map<String, DataSource> map = new HashMap<>();
        props.getRegions().forEach((regionKey, config) -> {
            map.put(regionKey + ":PRIMARY", new HikariDataSource(config.getPrimary()));
            map.put(regionKey + ":REPLICA", new HikariDataSource(config.getReplica()));
        });
        return map;
    }

    @Bean(ROUTING_DATASOURCE)
    public DataSource routingDataSource(
            @Qualifier(REGIONAL_DATASOURCES) Map<String, DataSource> regionalDataSources) {
        var ds = new RegionalRoutingDataSource();
        ds.setTargetDataSources(new HashMap<>(regionalDataSources));
        return ds;
    }

    @Primary
    @Bean(ROUTING_DATASOURCE_PROXY)
    public LazyConnectionDataSourceProxy routingDataSourceProxy(
            @Qualifier(ROUTING_DATASOURCE) DataSource routingDataSource) {
        return new LazyConnectionDataSourceProxy(routingDataSource);
    }

    @Primary
    @Bean(ROUTING_ENTITY_MANAGER_FACTORY)
    public LocalContainerEntityManagerFactoryBean routingEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier(ROUTING_DATASOURCE_PROXY) LazyConnectionDataSourceProxy proxy,
            ConfigurableListableBeanFactory beanFactory) {
        var emf = builder.dataSource(proxy)
                .packages("com.hmg.notification")
                .build();
        emf.getJpaPropertyMap().put(AvailableSettings.BEAN_CONTAINER, new SpringBeanContainer(beanFactory));
        return emf;
    }

    @Primary
    @Bean(ROUTING_TRANSACTION_MANAGER)
    public JpaTransactionManager routingTransactionManager(
            @Qualifier(ROUTING_ENTITY_MANAGER_FACTORY) EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
