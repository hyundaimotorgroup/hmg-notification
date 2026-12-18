package com.hmg.notification.integration.batch.billing.jobs.status.kakaotalk;

import com.hmg.notification.integration.batch.billing.model.entity.KakaotalkRecordVo;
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
public class KakaotalkRecordWriterConfig {

  private static final String QUERY = /*language=SQL*/ """
      UPDATE kakaotalk_records
      SET status = ?, csp_result_code = ?, delivered_at = ?, failed_at = ?, failed_reason = ?, updated_at = NOW(), updated_by = 'UNKNOWN'
      WHERE id = ? AND created_at = ?
      """;

  @Bean
  @StepScope
  public JdbcBatchItemWriter<KakaotalkRecordVo> kakaotalkRecordWriter(
      final DataSource adminDataSource) {
    return new JdbcBatchItemWriterBuilder<KakaotalkRecordVo>()
        .dataSource(adminDataSource)
        .sql(QUERY)
        .itemPreparedStatementSetter(new KakaotalkRecordStatusUpdateSetter())
        .build();
  }

  static class KakaotalkRecordStatusUpdateSetter implements
      ItemPreparedStatementSetter<KakaotalkRecordVo> {

    @Override
    public void setValues(final KakaotalkRecordVo item, final PreparedStatement ps)
        throws SQLException {
      log.info("Item: {}", item);
      ps.setString(1, item.status().name());
      ps.setString(2, item.cspResultCode());
      ps.setString(3, Optional.ofNullable(item.deliveredAt()).map(time -> time.withZoneSameInstant(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"))).orElse(null));
      ps.setString(4, Optional.ofNullable(item.failedAt()).map(time -> time.withZoneSameInstant(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"))).orElse(null));
      ps.setString(5, item.failedReason());
      ps.setLong(6, item.recordId());
      ps.setString(7, item.createdAt());
    }
  }

}
