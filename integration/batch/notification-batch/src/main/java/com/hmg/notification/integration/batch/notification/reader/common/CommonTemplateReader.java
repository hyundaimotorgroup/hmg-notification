package com.hmg.notification.integration.batch.notification.reader.common;

import jakarta.persistence.EntityManagerFactory;
import lombok.NonNull;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CommonTemplateReader {

    private final EntityManagerFactory entityManagerFactory;

    CommonTemplateReader(
            @NonNull final EntityManagerFactory entityManagerFactory
    ) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Bean
    @StepScope
    public JpaPagingItemReader<UUID> productIdReader() {
        return new JpaPagingItemReaderBuilder<UUID>()
                .name("productIdReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString(/* language=HQL */"SELECT p.id FROM ProductEntity p")
                .pageSize(100)
                .build();
    }

}
