package com.hmg.notification.infra.datasource.rdbms;

import static com.hmg.notification.infra.datasource.rdbms.TransactionRoutingDataSourceConfig.ROUTING_ENTITY_MANAGER_FACTORY;
import static com.hmg.notification.infra.datasource.rdbms.TransactionRoutingDataSourceConfig.ROUTING_TRANSACTION_MANAGER;

import com.hmg.notification.infra.datasource.rdbms.audit.SystemAuditorProvider;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(
    basePackages = "com.hmg.notification",
    excludeFilters = {
        @Filter(type = FilterType.REGEX, pattern = {"com.hmg.notification.base.domain.admin.*"})
    },
    entityManagerFactoryRef = ROUTING_ENTITY_MANAGER_FACTORY,
    transactionManagerRef = ROUTING_TRANSACTION_MANAGER
)
@EnableJpaAuditing(
    auditorAwareRef = "auditorProvider",
    dateTimeProviderRef = "auditingDateTimeProvider")
public class RdbmsConfig {

  @Bean
  public PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
    return new PersistenceExceptionTranslationPostProcessor();
  }

  @Bean
  public AuditorAware<String> auditorProvider() {
    return new SystemAuditorProvider();
  }

  @Bean(name = "matcherWithContainingStringAndIgnoringNullValue")
  public ExampleMatcher matcherWithContainingStringAndIgnoringNullValue() {
    return ExampleMatcher.matchingAll()
        .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING)
        .withIgnoreNullValues();
  }

  @Bean
  public DateTimeProvider auditingDateTimeProvider() {
    return () -> Optional.of(ZonedDateTime.now(ZoneId.of("UTC")));
  }
}
