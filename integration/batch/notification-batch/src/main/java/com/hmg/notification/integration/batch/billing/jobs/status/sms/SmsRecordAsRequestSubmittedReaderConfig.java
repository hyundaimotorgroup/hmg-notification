package com.hmg.notification.integration.batch.billing.jobs.status.sms;

import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordVo;
import com.hmg.notification.integration.batch.billing.model.mapper.SmsRecordMapper;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class SmsRecordAsRequestSubmittedReaderConfig {

  private static final String NAME = "SMS record stated as REQUEST_SUBMITTED reader";
  private static final String QUERY = /*language=SQL*/ """
      select BIN_TO_UUID(product_id) as product_id, BIN_TO_UUID(application_id) as application_id, BIN_TO_UUID(entry_id) as record_entry_id, id, request_target, type, csp_message_id, csp_recipient_seq, created_at
      from sms_records
      where ? <= created_at and created_at < ? and status = 'REQUEST_SUBMITTED'
      """;

  @Bean
  @StepScope
  public JdbcCursorItemReader<SmsRecordVo> smsRecordAsRequestSubmittedReader(
      final BillingBatchJobParameter billingBatchJobParameter,
      final DataSource replicaDataSource) {
    return new JdbcCursorItemReaderBuilder<SmsRecordVo>()
        .name(NAME)
        .sql(QUERY)
        .dataSource(replicaDataSource)
        .preparedStatementSetter(ps -> {
          ps.setString(
              1,
              billingBatchJobParameter.datetimeAsRecordOfLastMonthQueryParam());
          ps.setString(
              2,
              billingBatchJobParameter.datetimeNextAsRecordQueryParam());
        })
        .rowMapper(new SmsRecordMapper())
        .build();
  }

}
