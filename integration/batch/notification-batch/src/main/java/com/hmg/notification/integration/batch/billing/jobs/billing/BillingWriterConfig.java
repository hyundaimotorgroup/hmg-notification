package com.hmg.notification.integration.batch.billing.jobs.billing;

import com.hmg.notification.integration.batch.billing.model.entity.BillingVo;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import javax.sql.DataSource;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.ItemPreparedStatementSetter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BillingWriterConfig {

  private static final String QUERY = /*language=MySQL*/ """
      INSERT INTO billings (id, product_id, application_id, billing_key, region, vendor, application_type, billing_type, country_code, counter_unit, counter, price, currency, billing_year, billing_month, created_at, updated_at)
      VALUES (?, UUID_TO_BIN(?), UUID_TO_BIN(?), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
      ON DUPLICATE KEY UPDATE
        counter = ?,
        price = ?,
        updated_at = NOW()
      """;

  @Bean
  @StepScope
  public JdbcBatchItemWriter<BillingVo> billingItemWriter(
      final DataSource adminDataSource) {
    return new JdbcBatchItemWriterBuilder<BillingVo>()
        .dataSource(adminDataSource)
        .sql(QUERY)
        .itemPreparedStatementSetter(new BillingItemPreparedStatementSetter())
        .build();
  }

  static class BillingItemPreparedStatementSetter implements
      ItemPreparedStatementSetter<BillingVo> {

    @Override
    public void setValues(final BillingVo item, final PreparedStatement ps)
        throws SQLException {
      if (item.id() == null) {
        ps.setNull(1, Types.BIGINT);
      } else {
        ps.setLong(1, item.id());
      }
      ps.setString(2, item.productId().toString());
      ps.setString(3, item.applicationId().toString());
      ps.setString(4, item.billingKey());
      ps.setString(5, item.region().toString());
      ps.setString(6, item.vendor().toString());
      ps.setString(7, item.applicationType().toString());
      ps.setString(8, item.billingType().toString());
      ps.setString(9, item.countryCode());
      ps.setString(10, item.counterUnit());
      ps.setBigDecimal(11, item.counter());
      ps.setBigDecimal(12, item.price());
      ps.setString(13, item.currency());
      ps.setInt(14, item.year());
      ps.setInt(15, item.month());
      ps.setBigDecimal(16, item.counter());
      ps.setBigDecimal(17, item.price());
    }
  }

}
