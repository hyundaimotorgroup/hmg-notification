package com.hmg.notification.infra.datasource.rdbms;


import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import java.util.Map;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.orm.jpa.hibernate.SpringBeanContainer;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

@Slf4j
@Configuration
public class TransactionRoutingDataSourceConfig {

  private static final String PRIMARY_DATASOURCE = "primaryDataSource";
  private static final String REPLICA_DATASOURCE = "replicaDataSource";
  private static final String ADMIN_DATASOURCE = "adminDataSource";
  public static final String ADMIN_ENTITY_MANAGER_FACTORY = "adminEntityManagerFactory";
  public static final String ADMIN_TRANSACTION_MANAGER = "adminTransactionManager";
  private static final String ROUTING_DATASOURCE = "routingDataSource";
  private static final String ROUTING_DATASOURCE_PROXY = "routingDataSourceProxy";
  public static final String ROUTING_ENTITY_MANAGER_FACTORY = "routingEntityManagerFactory";
  public static final String ROUTING_TRANSACTION_MANAGER = "routingTransactionManager";

  @Bean
  @ConditionalOnProperty("spring.datasource.primary.url")
  @ConfigurationProperties("spring.datasource.primary")
  public DataSourceProperties primaryDataSourceProperties() {
    return new DataSourceProperties();
  }

  @Bean(PRIMARY_DATASOURCE)
  @ConditionalOnBean(name = "primaryDataSourceProperties")
  @ConfigurationProperties(prefix = "spring.datasource.primary.hikari")
  public HikariDataSource primaryDataSource(@Qualifier("primaryDataSourceProperties") DataSourceProperties primaryDataSourceProperties) {
    HikariDataSource dataSource = primaryDataSourceProperties.initializeDataSourceBuilder()
        .type(HikariDataSource.class)
        .build();
    dataSource.setPoolName(primaryDataSourceProperties.getName());
    return dataSource;
  }

  @Bean
  @ConditionalOnProperty("spring.datasource.replica.url")
  @ConfigurationProperties("spring.datasource.replica")
  public DataSourceProperties replicaDataSourceProperties() {
    return new DataSourceProperties();
  }

  @Bean(REPLICA_DATASOURCE)
  @ConditionalOnBean(name = "replicaDataSourceProperties")
  @ConfigurationProperties(prefix = "spring.datasource.replica.hikari")
  public HikariDataSource replicaDataSource(@Qualifier("replicaDataSourceProperties") DataSourceProperties replicaDataSourceProperties) {
    HikariDataSource dataSource = replicaDataSourceProperties.initializeDataSourceBuilder()
        .type(HikariDataSource.class)
        .build();
    dataSource.setPoolName(replicaDataSourceProperties.getName());
    return dataSource;
  }

  @Bean
  @ConditionalOnMissingBean(name = "adminDataSourceProperties")
  @ConfigurationProperties("spring.datasource.admin")
  public DataSourceProperties adminDataSourceProperties() {
    return new DataSourceProperties();
  }

  @Bean(ADMIN_DATASOURCE)
  @ConditionalOnMissingBean(name = "adminDataSource")
  @ConditionalOnBean(name = "adminDataSourceProperties")
  @ConfigurationProperties(prefix = "spring.datasource.admin.hikari")
  public HikariDataSource adminDataSource(DataSourceProperties adminDataSourceProperties) {
    HikariDataSource dataSource = adminDataSourceProperties.initializeDataSourceBuilder()
        .type(HikariDataSource.class)
        .build();
    dataSource.setPoolName(adminDataSourceProperties.getName());
    return dataSource;
  }

  @Bean(ADMIN_ENTITY_MANAGER_FACTORY)
  @ConditionalOnMissingBean(name = "adminEntityManagerFactory")
  @ConditionalOnBean(name = ADMIN_DATASOURCE)
  public LocalContainerEntityManagerFactoryBean adminEntityManagerFactory(
      final EntityManagerFactoryBuilder entityManagerFactoryBuilder,
      @Qualifier(ADMIN_DATASOURCE) final HikariDataSource adminDataSource) {
    return entityManagerFactoryBuilder.dataSource(adminDataSource)
        .packages("com.hmg.notification.base.domain.admin")
        .build();
  }

  @Bean(ADMIN_TRANSACTION_MANAGER)
  @ConditionalOnMissingBean(name = "adminTransactionManager")
  @ConditionalOnBean(name = ADMIN_ENTITY_MANAGER_FACTORY)
  public JpaTransactionManager adminTransactionManager(
      @Qualifier(ADMIN_ENTITY_MANAGER_FACTORY) final EntityManagerFactory entityManagerFactory) {
    return new JpaTransactionManager(entityManagerFactory);
  }

  @Bean(ROUTING_DATASOURCE)
  @ConditionalOnMissingBean(name = "routingDataSource")
  @ConditionalOnBean(name = {PRIMARY_DATASOURCE, REPLICA_DATASOURCE})
  @DependsOn({PRIMARY_DATASOURCE, REPLICA_DATASOURCE})
  public DataSource routingDataSource(
      @Qualifier(PRIMARY_DATASOURCE) HikariDataSource primaryDataSource,
      @Qualifier(REPLICA_DATASOURCE) HikariDataSource replicaDataSource) {
    TransactionRoutingDataSource routingDataSource = new TransactionRoutingDataSource();
    Map<Object, Object> dataSourceMap = Map.of(
        DataSourceType.READ_WRITE, primaryDataSource,
        DataSourceType.READ_ONLY, replicaDataSource
    );
    routingDataSource.setTargetDataSources(dataSourceMap);
    routingDataSource.setDefaultTargetDataSource(primaryDataSource);
    return routingDataSource;
  }

  @Bean(ROUTING_DATASOURCE_PROXY)
  @Primary
  @ConditionalOnMissingBean(name = "routingDataSourceProxy")
  @DependsOn(ROUTING_DATASOURCE)
  public LazyConnectionDataSourceProxy dataSource(DataSource routingDataSource) {
    return new LazyConnectionDataSourceProxy(routingDataSource);
  }

  @Bean(ROUTING_ENTITY_MANAGER_FACTORY)
  @Primary
  @ConditionalOnMissingBean(name = "routingEntityManagerFactory")
  @ConditionalOnBean(name = ROUTING_DATASOURCE_PROXY)
  public LocalContainerEntityManagerFactoryBean routingEntityManagerFactory(
      final EntityManagerFactoryBuilder entityManagerFactoryBuilder,
      @Qualifier(ROUTING_DATASOURCE_PROXY) final LazyConnectionDataSourceProxy dataSource,
      ConfigurableListableBeanFactory beanFactory) {
    var entityManagerFactoryBean = entityManagerFactoryBuilder.dataSource(dataSource)
        .packages("com.hmg.notification")
        .build();
    entityManagerFactoryBean.getJpaPropertyMap().put(AvailableSettings.BEAN_CONTAINER, new SpringBeanContainer(beanFactory));
    return entityManagerFactoryBean;
  }

  @Bean(ROUTING_TRANSACTION_MANAGER)
  @Primary
  @ConditionalOnMissingBean(name = "routingTransactionManager")
  public JpaTransactionManager routingTransactionManager(
      @Qualifier(ROUTING_ENTITY_MANAGER_FACTORY) final EntityManagerFactory entityManagerFactory) {
    return new JpaTransactionManager(entityManagerFactory);
  }
}
