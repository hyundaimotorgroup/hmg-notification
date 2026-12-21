package com.hmg.notification.integration.batch.notification.reader.auth;

import com.hmg.notification.base.domain.admin.product.ApiKeyEntity;
import com.hmg.notification.integration.batch.notification.parameter.DateTimeJobParameter;
import jakarta.persistence.EntityManagerFactory;
import lombok.NonNull;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ApiKeyReader {

    private final EntityManagerFactory entityManagerFactory;
    private final DateTimeJobParameter dateTimeJobParameter;

    public ApiKeyReader(
            @NonNull final EntityManagerFactory entityManagerFactory,
            @NonNull final DateTimeJobParameter dateTimeJobParameter) {
        this.entityManagerFactory = entityManagerFactory;
        this.dateTimeJobParameter = dateTimeJobParameter;
    }

    @Bean
    @StepScope
    public JpaPagingItemReader<ApiKeyEntity> enabledApiKeyReader() {
        return new JpaPagingItemReaderBuilder<ApiKeyEntity>()
                .name("apiKeyReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(/* language=HQL */
                        "SELECT apiKey FROM ApiKeyEntity apiKey WHERE apiKey.createdAt BETWEEN :startTime AND current_timestamp")
                .parameterValues(Map.of("startTime", dateTimeJobParameter.getStartTime()))
                .pageSize(100)
                .build();
    }
}
