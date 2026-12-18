package com.hmg.notification.integration.batch.billing.jobs.segment;

import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVo;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.ItemPreparedStatementSetter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BillingSegmentWriterConfig {

  private static final String QUERY = /*language=SQL*/ """
      INSERT INTO billing_segments
      (product_id, application_id, billing_key, region, vendor, application_type, billing_type, country_code, counter_unit, counter, segment, status, failed_reason, created_at)
      VALUES (UUID_TO_BIN(?), UUID_TO_BIN(?), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())
      ON DUPLICATE KEY UPDATE
        counter = ?,
        status = ?,
        failed_reason = ?
      """;

  @Bean
  @StepScope
  public JdbcBatchItemWriter<BillingSegmentVo> billingSegmentWriter(
      final DataSource adminDataSource) {
    return new JdbcBatchItemWriterBuilder<BillingSegmentVo>()
        .dataSource(adminDataSource)
        .sql(QUERY)
        .itemPreparedStatementSetter(new BillingSegmentItemPreparedStatementSetter())
        .build();
  }

  static class BillingSegmentItemPreparedStatementSetter implements
      ItemPreparedStatementSetter<BillingSegmentVo> {

    @Override
    public void setValues(final BillingSegmentVo item, final PreparedStatement ps)
        throws SQLException {
      ps.setString(1, item.productId().toString());
      ps.setString(2, item.applicationId().toString());
      ps.setString(3, item.billingKey() == null ? "" : item.billingKey());
      ps.setString(4, item.region().toString());
      ps.setString(5, item.vendor().toString());
      ps.setString(6, item.applicationType().toString());
      ps.setString(7, item.billingType().toString());
      ps.setString(8, item.countryCode() == null ? "" : item.countryCode());
      ps.setString(9, item.counterUnit());
      ps.setBigDecimal(10, item.counter());
      ps.setString(11, item.segment());
      ps.setString(12, item.status());
      ps.setString(13, item.failedReason());
      ps.setBigDecimal(14, item.counter());
      ps.setString(15, item.status());
      ps.setString(16, item.failedReason());
    }
  }

}
