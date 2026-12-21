package com.hmg.notification.integration.batch.notification.reader.push;

import com.hmg.notification.base.common.dto.push.enumerate.PushScheduledStatusType;
import com.hmg.notification.base.domain.push.schedule.PushMessageScheduleEntity;
import jakarta.persistence.EntityManagerFactory;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.hibernate.jpa.HibernateHints;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PushScheduledMessageReader {

  private final EntityManagerFactory entityManagerFactory;

  @Bean
  @StepScope
  public JpaPagingItemReader<PushMessageScheduleEntity> getPushScheduledMessages() {
    var reader = new JpaPagingItemReader<PushMessageScheduleEntity>(entityManagerFactory) {
      @Override
      public int getPage() {
        return 0;
      }
    };

    reader.setName("pushScheduledMessageReader");
    reader.setEntityManagerFactory(entityManagerFactory);
    reader.setQueryString( /* language=HQL */
        """
            SELECT e
              FROM PushMessageScheduleEntity e 
              WHERE (e.status=:status AND e.scheduledAt < current_timestamp)
                OR e.status = :cancelStatus
        """
    );

    reader.setParameterValues(
        Map.of(
            "status", PushScheduledStatusType.SCHEDULE_WAITING,
            "cancelStatus", PushScheduledStatusType.SCHEDULE_CANCELED
            )
    );
    reader.setHintValues(Map.of(HibernateHints.HINT_LIMIT_IN_MEMORY, true));
    reader.setPageSize(100);

    return reader;
  }


}
