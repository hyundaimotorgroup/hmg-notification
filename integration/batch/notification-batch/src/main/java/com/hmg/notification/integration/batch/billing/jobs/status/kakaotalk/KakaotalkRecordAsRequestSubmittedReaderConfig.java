package com.hmg.notification.integration.batch.billing.jobs.status.kakaotalk;

import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.model.entity.KakaotalkRecordVo;
import com.hmg.notification.integration.batch.billing.model.mapper.KakaotalkRecordMapper;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class KakaotalkRecordAsRequestSubmittedReaderConfig {

  private static final String NAME = "Kakaotalk record stated as REQUEST_SUBMITTED reader";
  private static final String QUERY = /*language=SQL*/ """
      select BIN_TO_UUID(product_id) as product_id, BIN_TO_UUID(application_id) as application_id, BIN_TO_UUID(entry_id) as record_entry_id, id, nhn_request_id as csp_message_id, nhn_recipient_seq as csp_recipient_seq, created_at
      from kakaotalk_records
      where ? <= created_at and created_at < ? and status = 'REQUEST_SUBMITTED'
      """;

  @Bean
  @StepScope
  public JdbcCursorItemReader<KakaotalkRecordVo> kakaotalkRecordAsRequestSubmittedReader(
      final BillingBatchJobParameter billingBatchJobParameter,
      final DataSource replicaDataSource) {
    return new JdbcCursorItemReaderBuilder<KakaotalkRecordVo>()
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
        .rowMapper(new KakaotalkRecordMapper())
        .build();
  }

}
