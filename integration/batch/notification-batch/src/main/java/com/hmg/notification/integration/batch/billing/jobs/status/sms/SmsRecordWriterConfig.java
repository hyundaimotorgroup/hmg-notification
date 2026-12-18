package com.hmg.notification.integration.batch.billing.jobs.status.sms;

import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordVo;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.ItemPreparedStatementSetter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class SmsRecordWriterConfig {

  private static final String QUERY = /*language=SQL*/ """
      UPDATE sms_records
      SET status = ?, csp_result_code = ?, csp_message_status = ?, delivered_at = ?, failed_at = ?, failed_reason = ?, updated_at = NOW(), updated_by = 'UNKNOWN'
      WHERE id = ? AND created_at = ?
      """;

  @Bean
  @StepScope
  public JdbcBatchItemWriter<SmsRecordVo> smsRecordWriter(
      final DataSource adminDataSource) {
    return new JdbcBatchItemWriterBuilder<SmsRecordVo>()
        .dataSource(adminDataSource)
        .sql(QUERY)
        .itemPreparedStatementSetter(new SmsRecordStatusUpdateSetter())
        .build();
  }

  static class SmsRecordStatusUpdateSetter implements
      ItemPreparedStatementSetter<SmsRecordVo> {

    @Override
    public void setValues(final SmsRecordVo item, final PreparedStatement ps)
        throws SQLException {
      log.info("Item: {}", item);
      ps.setString(1, item.status().name());
      ps.setString(2, item.cspResultCode());
      ps.setString(3, item.cspMessageStatus());
      ps.setString(4, Optional.ofNullable(item.deliveredAt()).map(time -> time.withZoneSameInstant(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"))).orElse(null));
      ps.setString(5, Optional.ofNullable(item.failedAt()).map(time -> time.withZoneSameInstant(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"))).orElse(null));
      ps.setString(6, item.failedReason());
      ps.setLong(7, item.recordId());
      ps.setString(8, item.createdAt());
    }
  }

}
