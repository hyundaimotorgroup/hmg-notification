package com.hmg.notification.integration.batch.notification.step.auth;


import com.hmg.notification.base.domain.admin.product.ApiKeyEntity;
import com.hmg.notification.base.domain.admin.product.model.dto.ApiKeyDetailDto;
import com.hmg.notification.integration.batch.notification.processor.auth.ApiKeyProcessor;
import com.hmg.notification.integration.batch.notification.reader.auth.ApiKeyReader;
import com.hmg.notification.integration.batch.notification.writer.auth.ApiKeyWriter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.stereotype.Component;

import static com.hmg.notification.integration.batch.notification.job.ApiKeyCacheJobConfiguration.DEFAULT_CHUNK_SIZE;

@Slf4j
@Component
public class ApiKeyCacheStep {

    public static final String API_KEY_CACHE_SAVE_STEP_NAME = "apiKeyCacheSaveStep";

    private final ApiKeyProcessor apiKeyProcessor;
    private final ApiKeyWriter apiKeyWriter;
    private final ApiKeyReader apiKeyReader;

    ApiKeyCacheStep(
            @NonNull final ApiKeyProcessor apiKeyProcessor,
            @NonNull final ApiKeyWriter apiKeyWriter,
            @NonNull final ApiKeyReader apiKeyReader) {
        this.apiKeyProcessor = apiKeyProcessor;
        this.apiKeyWriter = apiKeyWriter;
        this.apiKeyReader = apiKeyReader;
    }

    @Bean(API_KEY_CACHE_SAVE_STEP_NAME)
    @JobScope
    public Step apiKeyCacheSaveStep(
            @Value("#{jobParameters[chunkSize]}") final Integer chunkSize,
            JobRepository jobRepository,
            JpaTransactionManager jpaTransactionManager) {
        return new StepBuilder(API_KEY_CACHE_SAVE_STEP_NAME, jobRepository)
                .<ApiKeyEntity, ApiKeyDetailDto>chunk(
                        chunkSize != null ? chunkSize : DEFAULT_CHUNK_SIZE,
                        jpaTransactionManager)
                .reader(apiKeyReader.enabledApiKeyReader())
                .processor(apiKeyProcessor.apiKeyConvertProcessor())
                .writer(apiKeyWriter.apiKeyCacheWriter())
                .build();
    }
}
