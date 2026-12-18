package com.hmg.notification.integration.batch.notification.reader.kakaotalk;

import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateEntity;
import com.hmg.notification.integration.batch.notification.parameter.DateTimeJobParameter;
import jakarta.persistence.EntityManagerFactory;
import lombok.NonNull;
import org.hibernate.jpa.HibernateHints;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class KakaotalkTemplateReader {

    private final EntityManagerFactory entityManagerFactory;
    private final DateTimeJobParameter dateTimeJobParameter;

    public KakaotalkTemplateReader(
            @NonNull final EntityManagerFactory entityManagerFactory,
            @NonNull final DateTimeJobParameter dateTimeJobParameter) {
        this.entityManagerFactory = entityManagerFactory;
        this.dateTimeJobParameter = dateTimeJobParameter;
    }

    public JpaPagingItemReader<KakaotalkTemplateEntity> kakaotalkEnableTemplateReader() {
        return new JpaPagingItemReaderBuilder<KakaotalkTemplateEntity>()
                .name("kakaotalkTemplateReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(/* language=HQL */
                        "SELECT t FROM KakaotalkTemplateEntity t WHERE t.updatedAt BETWEEN :startTime AND :endTime")
                .parameterValues(Map.of(
                        "startTime", dateTimeJobParameter.getStartTime(),
                        "endTime", dateTimeJobParameter.getEndTime()
                ))
                .hintValues(Map.of(HibernateHints.HINT_LIMIT_IN_MEMORY, true))
                .pageSize(100)
                .build();
    }
}
