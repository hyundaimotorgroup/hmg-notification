package com.hmg.notification.integration.batch.notification.reader.sms;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsScheduledStatusType;
import com.hmg.notification.base.domain.sms.schedule.SmsMessageScheduleEntity;
import jakarta.persistence.EntityManagerFactory;
import java.util.Map;
import lombok.NonNull;
import org.hibernate.jpa.HibernateHints;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class SmsScheduledMessageReader {

  private final EntityManagerFactory entityManagerFactory;

  public SmsScheduledMessageReader(
      @NonNull final EntityManagerFactory entityManagerFactory) {
    this.entityManagerFactory = entityManagerFactory;
  }

  @Bean
  @StepScope
  public JpaPagingItemReader<SmsMessageScheduleEntity> getScheduledMessages() {
    var reader = new JpaPagingItemReader<SmsMessageScheduleEntity>(entityManagerFactory) {
      @Override
      public int getPage() {
        return 0;
      }
    };

    reader.setName("smsScheduledMessageReader");
    reader.setEntityManagerFactory(entityManagerFactory);
    reader.setQueryString(/* language=HQL */
        "SELECT e FROM SmsMessageScheduleEntity e " +
            " WHERE (e.status=:status AND e.scheduledAt < current_timestamp) " +
            " OR e.status=:cancelStatus "
    );
    reader.setParameterValues(
        Map.of("status", SmsScheduledStatusType.SCHEDULE_WAITING, "cancelStatus",
            SmsScheduledStatusType.SCHEDULE_CANCELED));
    reader.setHintValues(Map.of(HibernateHints.HINT_LIMIT_IN_MEMORY, true));
    reader.setPageSize(100);

    return reader;
  }
}
