package com.hmg.notification.integration.batch.notification.reader.email;

import com.hmg.notification.base.domain.email.template.EmailTemplateEntryWithPayloadEntity;
import com.hmg.notification.integration.batch.notification.parameter.DateTimeJobParameter;
import jakarta.persistence.EntityManagerFactory;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.jpa.HibernateHints;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class EmailTemplateReader {

    private final EntityManagerFactory entityManagerFactory;
    private final DateTimeJobParameter dateTimeJobParameter;

    public EmailTemplateReader(
            @NonNull final EntityManagerFactory entityManagerFactory,
            @NonNull final DateTimeJobParameter dateTimeJobParameter) {
        this.entityManagerFactory = entityManagerFactory;
        this.dateTimeJobParameter = dateTimeJobParameter;
    }

    @Bean
    @StepScope
    public JpaPagingItemReader<EmailTemplateEntryWithPayloadEntity> emailEnableTemplateReader() {
        return new JpaPagingItemReaderBuilder<EmailTemplateEntryWithPayloadEntity>()
                .name("emailTemplateReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(/* language=HQL */
                        "SELECT e FROM EmailTemplateEntryWithPayloadEntity e join fetch e.payloads p WHERE p.archived=false AND e.updatedAt BETWEEN :startTime AND :endTime")
                .parameterValues(Map.of(
                        "startTime", dateTimeJobParameter.getStartTime(),
                        "endTime", dateTimeJobParameter.getEndTime()
                ))
                .hintValues(Map.of(HibernateHints.HINT_LIMIT_IN_MEMORY, true))
                .pageSize(100)
                .build();
    }
}
