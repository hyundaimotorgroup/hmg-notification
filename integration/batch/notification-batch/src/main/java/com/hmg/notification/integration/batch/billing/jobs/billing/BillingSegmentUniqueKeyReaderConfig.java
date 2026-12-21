package com.hmg.notification.integration.batch.billing.jobs.billing;

import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVoKey;
import com.hmg.notification.integration.batch.billing.model.mapper.BillingSegmentKeyMapper;
import javax.sql.DataSource;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BillingSegmentUniqueKeyReaderConfig {

  private static final String NAME = "billing segment unique key reader";

  private static final String QUERY = /*language=SQL*/ """
      SELECT DISTINCT BIN_TO_UUID(product_id) AS product_id, BIN_TO_UUID(application_id) AS application_id, billing_key, region, vendor, application_type, billing_type, counter_unit
      FROM billing_segments
      WHERE segment LIKE ? AND status = 'SUCCESS'
      """;

  @Bean
  @StepScope
  public JdbcCursorItemReader<BillingSegmentVoKey> billingSegmentUniqueKeyReader(
      final DataSource replicaDataSource,
      final BillingBatchJobParameter billingBatchJobParameter) {
    final var billingSegmentKeyMapper = new BillingSegmentKeyMapper();
    return new JdbcCursorItemReaderBuilder<BillingSegmentVoKey>().dataSource(replicaDataSource)
        .name(NAME)
        .sql(QUERY)
        .rowMapper(billingSegmentKeyMapper)
        .preparedStatementSetter(ps -> {
          ps.setString(1, billingBatchJobParameter.datetimeAsSegmentQueryParam() + "%");
        })
        .build();
  }

}
