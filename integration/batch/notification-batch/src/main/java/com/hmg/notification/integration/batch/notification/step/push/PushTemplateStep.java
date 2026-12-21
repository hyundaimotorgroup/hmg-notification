package com.hmg.notification.integration.batch.notification.step.push;

import com.hmg.notification.base.domain.push.template.PushTemplateEntryWithPayloadsEntity;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateDetailDto;
import com.hmg.notification.integration.batch.notification.processor.push.PushTemplateProcessor;
import com.hmg.notification.integration.batch.notification.reader.push.PushTemplateReader;
import com.hmg.notification.integration.batch.notification.writer.push.PushTemplateWriter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;

import static com.hmg.notification.integration.batch.notification.job.TemplateJobConfiguration.DEFAULT_CHUNK_SIZE;

@Configuration
@Slf4j
public class PushTemplateStep {

    private static final String PUSH_TEMPLATE_SAVE_STEP_NAME = "pushTemplateSaveStep";

    private final PushTemplateReader pushTemplateReader;
    private final PushTemplateProcessor pushTemplateProcessor;
    private final PushTemplateWriter pushTemplateWriter;

    PushTemplateStep(
            @NonNull final PushTemplateReader pushTemplateReader,
            @NonNull final PushTemplateProcessor pushTemplateProcessor,
            @NonNull final PushTemplateWriter pushTemplateWriter) {
        this.pushTemplateReader = pushTemplateReader;
        this.pushTemplateProcessor = pushTemplateProcessor;
        this.pushTemplateWriter = pushTemplateWriter;
    }

    @Bean(PUSH_TEMPLATE_SAVE_STEP_NAME)
    @JobScope
    public Step pushTemplateSaveStep(
            @Value("#{jobParameters[chunkSize]}") final Integer chunkSize,
            JobRepository jobRepository, JpaTransactionManager jpaTransactionManager
    ) {
        return new StepBuilder(PUSH_TEMPLATE_SAVE_STEP_NAME, jobRepository)
                .<PushTemplateEntryWithPayloadsEntity, PushTemplateDetailDto>chunk(
                        chunkSize != null ? chunkSize : DEFAULT_CHUNK_SIZE,
                        jpaTransactionManager)
                .reader(pushTemplateReader.pushEnableTemplateReader())
                .processor(pushTemplateProcessor.toPushTemplatePayloadDetailDto())
                .writer(pushTemplateWriter.pushTemplateSaveWriter())
                .build();
    }
}
