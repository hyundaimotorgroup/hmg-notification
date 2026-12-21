package com.hmg.notification.integration.batch.notification.reader.email;

import com.hmg.notification.base.common.dto.email.enumerate.EmailScheduledStatusType;
import com.hmg.notification.base.domain.email.schedule.EmailMessageScheduleEntity;
import jakarta.persistence.EntityManagerFactory;
import java.util.Map;
import lombok.NonNull;
import org.hibernate.jpa.HibernateHints;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class EmailScheduledMessageReader {

  private final EntityManagerFactory entityManagerFactory;

  public EmailScheduledMessageReader(
      @NonNull final EntityManagerFactory entityManagerFactory) {
    this.entityManagerFactory = entityManagerFactory;
  }

  @Bean
  @StepScope
  public JpaPagingItemReader<EmailMessageScheduleEntity> getEmailScheduledMessages() {
    var reader = new JpaPagingItemReader<EmailMessageScheduleEntity>(entityManagerFactory) {
      @Override
      public int getPage() {
        return 0;
      }
    };

    reader.setName("emailScheduledMessageReader");
    reader.setEntityManagerFactory(entityManagerFactory);
    reader.setQueryString(/* language=HQL */
        """
                SELECT e 
                  FROM EmailMessageScheduleEntity e 
                    WHERE (e.status=:status AND e.scheduledAt < current_timestamp)
                      OR e.status=:cancelStatus
            
            """
    );
    reader.setParameterValues(
        Map.of("status", EmailScheduledStatusType.SCHEDULE_WAITING, "cancelStatus",
            EmailScheduledStatusType.SCHEDULE_CANCELED));
    reader.setHintValues(Map.of(HibernateHints.HINT_LIMIT_IN_MEMORY, true));
    reader.setPageSize(100);

    return reader;
  }
}
