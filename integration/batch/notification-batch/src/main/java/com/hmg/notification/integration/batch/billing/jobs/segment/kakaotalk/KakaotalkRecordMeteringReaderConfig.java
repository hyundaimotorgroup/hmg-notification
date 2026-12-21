package com.hmg.notification.integration.batch.billing.jobs.segment.kakaotalk;

import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.model.entity.KakaotalkRecordMeteringVo;
import com.hmg.notification.integration.batch.billing.model.mapper.KakaotalkRecordMeteringMapper;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class KakaotalkRecordMeteringReaderConfig {

  private static final String NAME = "KAKAOTALK record stated as DELIVERED reader";
  private static final String QUERY = /*language=SQL*/ """
      select BIN_TO_UUID(product_id) as product_id, BIN_TO_UUID(application_id) as application_id, COUNT(id) as total_count
      from kakaotalk_records
      where ? <= delivered_at AND delivered_at < ? AND status = 'DELIVERED' AND created_at >= ?
      group by product_id, application_id
      """;

  @Bean
  @StepScope
  public JdbcCursorItemReader<KakaotalkRecordMeteringVo> kakaotalkRecordAsDeliveredReader(
      final BillingBatchJobParameter billingBatchJobParameter,
      final DataSource replicaDataSource) {
    return new JdbcCursorItemReaderBuilder<KakaotalkRecordMeteringVo>().dataSource(replicaDataSource)
        .name(NAME)
        .sql(QUERY)
        .rowMapper(new KakaotalkRecordMeteringMapper())
        .preparedStatementSetter(ps -> {
          ps.setString(1, billingBatchJobParameter.datetimeAsRecordQueryParam());
          ps.setString(2, billingBatchJobParameter.datetimeNextAsRecordQueryParam());
          ps.setString(3, billingBatchJobParameter.datetimeAsRecordOfLastMonthQueryParam());
        })
        .build();
  }
}
