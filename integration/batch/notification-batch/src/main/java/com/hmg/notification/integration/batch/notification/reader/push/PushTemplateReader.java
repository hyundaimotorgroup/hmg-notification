package com.hmg.notification.integration.batch.notification.reader.push;

import com.hmg.notification.base.domain.push.template.PushTemplateEntryWithPayloadsEntity;
import com.hmg.notification.integration.batch.notification.parameter.DateTimeJobParameter;
import jakarta.persistence.EntityManagerFactory;
import lombok.NonNull;
import org.hibernate.jpa.HibernateHints;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PushTemplateReader {

    private final EntityManagerFactory entityManagerFactory;
    private final DateTimeJobParameter dateTimeJobParameter;

    PushTemplateReader(
            @NonNull final EntityManagerFactory entityManagerFactory,
            @NonNull final DateTimeJobParameter dateTimeJobParameter) {
        this.entityManagerFactory = entityManagerFactory;
        this.dateTimeJobParameter = dateTimeJobParameter;
    }

    public JpaPagingItemReader<PushTemplateEntryWithPayloadsEntity> pushEnableTemplateReader() {
        return new JpaPagingItemReaderBuilder<PushTemplateEntryWithPayloadsEntity>()
                .name("pushEnableTemplateReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(/* language=HQL */
                        "SELECT e FROM PushTemplateEntryWithPayloadsEntity e join fetch e.payloads p WHERE p.archived=false AND e.updatedAt BETWEEN :startTime AND :endTime")
                .parameterValues(Map.of(
                        "startTime", dateTimeJobParameter.getStartTime(),
                        "endTime", dateTimeJobParameter.getEndTime()
                ))
                .hintValues(Map.of(HibernateHints.HINT_LIMIT_IN_MEMORY, true))
                .pageSize(100)
                .build();
    }
}
