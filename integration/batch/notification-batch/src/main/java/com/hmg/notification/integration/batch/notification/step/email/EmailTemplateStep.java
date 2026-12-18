package com.hmg.notification.integration.batch.notification.step.email;


import com.hmg.notification.base.domain.email.template.EmailTemplateEntryWithPayloadEntity;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryPayloadsDetailDto;
import com.hmg.notification.integration.batch.notification.processor.email.EmailTemplateProcessor;
import com.hmg.notification.integration.batch.notification.reader.email.EmailTemplateReader;
import com.hmg.notification.integration.batch.notification.writer.email.EmailTemplateWriter;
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

import static com.hmg.notification.integration.batch.notification.job.TemplateJobConfiguration.DEFAULT_CHUNK_SIZE;

@Slf4j
@Component
public class EmailTemplateStep {

    public static final String EMAIL_TEMPLATE_SAVE_STEP_NAME = "emailTemplateSaveStep";

    private final EmailTemplateProcessor emailTemplateProcessor;
    private final EmailTemplateWriter emailTemplateWriter;
    private final EmailTemplateReader emailTemplateReader;

    EmailTemplateStep(
            @NonNull final EmailTemplateProcessor emailTemplateProcessor,
            @NonNull final EmailTemplateWriter emailTemplateWriter,
            @NonNull final EmailTemplateReader emailTemplateReader
    ) {
        this.emailTemplateProcessor = emailTemplateProcessor;
        this.emailTemplateWriter = emailTemplateWriter;
        this.emailTemplateReader = emailTemplateReader;
    }

    @JobScope
    @Bean
    public Step emailTemplateSaveStep(
            @Value("#{jobParameters[chunkSize]}") final Integer chunkSize,
            JobRepository jobRepository, JpaTransactionManager jpaTransactionManager) {
        return new StepBuilder(EMAIL_TEMPLATE_SAVE_STEP_NAME, jobRepository)
                .<EmailTemplateEntryWithPayloadEntity, EmailTemplateEntryPayloadsDetailDto>chunk(
                        chunkSize != null ? chunkSize : DEFAULT_CHUNK_SIZE,
                        jpaTransactionManager)
                .reader(emailTemplateReader.emailEnableTemplateReader())
                .processor(emailTemplateProcessor.getEmailTemplateProcessor())
                .writer(emailTemplateWriter.emailTemplateSaveWriter())
                .build();
    }
}
