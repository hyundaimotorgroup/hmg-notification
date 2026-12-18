package com.hmg.notification.integration.batch.notification.job;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class ApiKeyCacheJobConfiguration {

    public static final String JOB_NAME = "apiKeyCacheJob";

    public static final int DEFAULT_CHUNK_SIZE = 100;

    public static String getApiKeyCacheKey(UUID apiKey) {
        return "auth:" + apiKey.toString();
    }

    @Bean
    public Job apiKeyCacheJob(
            JobRepository jobRepository,
            Step apiKeyCacheSaveStep
    ) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(apiKeyCacheSaveStep)
                .build();
    }
}
