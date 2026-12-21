package com.hmg.notification.integration.batch.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

@TestConfiguration
@Profile("test")
public class BatchTestConfig {

  @Bean
  public DataSourceInitializer batchSchemaInitializer(
      @Qualifier(BatchDatasourceConfig.BATCH_DATASOURCE) DataSource batchDataSource) {
    var populator = new ResourceDatabasePopulator();
    populator.addScript(new ClassPathResource("org/springframework/batch/core/schema-h2.sql"));
    populator.setContinueOnError(true);

    var init = new DataSourceInitializer();
    init.setDataSource(batchDataSource);
    init.setDatabasePopulator(populator);
    return init;
  }
}
