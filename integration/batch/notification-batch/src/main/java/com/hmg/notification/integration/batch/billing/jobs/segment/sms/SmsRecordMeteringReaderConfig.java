package com.hmg.notification.integration.batch.billing.jobs.segment.sms;

import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordMeteringVo;
import com.hmg.notification.integration.batch.billing.model.mapper.SmsRecordMeteringMapper;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class SmsRecordMeteringReaderConfig {

  private static final String NAME = "SMS record stated as DELIVERED reader";
  private static final String QUERY = /*language=SQL*/ """
      select BIN_TO_UUID(product_id) as product_id, BIN_TO_UUID(application_id) as application_id, billing_key, request_target, type, country_code, COUNT(id) as total_count, SUM(total_message_parts) as total_message_parts, SUM(total_message_price) as total_message_price, SUM(total_carrier_fee) as total_carrier_fee
      from sms_records
      where ? <= delivered_at AND delivered_at < ? AND status = 'DELIVERED' AND created_at >= ?
      group by product_id, application_id, billing_key, request_target, type, country_code;
      """;

  @Bean
  @StepScope
  public JdbcCursorItemReader<SmsRecordMeteringVo> smsRecordAsDeliveredReader(
      final BillingBatchJobParameter billingBatchJobParameter,
      final DataSource replicaDataSource) {
    return new JdbcCursorItemReaderBuilder<SmsRecordMeteringVo>().dataSource(replicaDataSource)
        .name(NAME)
        .sql(QUERY)
        .rowMapper(new SmsRecordMeteringMapper())
        .preparedStatementSetter(ps -> {
          ps.setString(1, billingBatchJobParameter.datetimeAsRecordQueryParam());
          ps.setString(2, billingBatchJobParameter.datetimeNextAsRecordQueryParam());
          ps.setString(3, billingBatchJobParameter.datetimeAsRecordOfLastMonthQueryParam());
        })
        .build();
  }
}
