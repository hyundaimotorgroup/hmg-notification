package com.hmg.notification.integration.batch.notification.job;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemplateJobConfiguration {

    public static final String JOB_NAME = "templateCacheJob";

    public static final int DEFAULT_CHUNK_SIZE = 100;
    public static final String TEMPLATE_KEY_FORMAT = "templates:%s:{%s}:%s";

    @Bean
    public Job templateCacheJob(
            JobRepository jobRepository,
            Step emailTemplateSaveStep,
            Step smsTemplateSaveStep,
            Step kakaotalkTemplateSaveStep,
            Step pushTemplateSaveStep
    ) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(emailTemplateSaveStep)
                .on("*").to(smsTemplateSaveStep)
                .from(smsTemplateSaveStep)
                .on("*").to(kakaotalkTemplateSaveStep)
                .from(kakaotalkTemplateSaveStep)
                .on("*").to(pushTemplateSaveStep)
                .end()
                .build();
    }
}
