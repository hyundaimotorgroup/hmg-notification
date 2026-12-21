package com.hmg.notification.integration.batch.notification.step.sms;

import com.hmg.notification.base.domain.sms.template.SmsTemplateEntryWithPayloadEntity;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import com.hmg.notification.integration.batch.notification.processor.sms.SmsTemplateProcessor;
import com.hmg.notification.integration.batch.notification.reader.sms.SmsTemplateReader;
import com.hmg.notification.integration.batch.notification.writer.sms.SmsTemplateWriter;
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
public class SmsTemplateStep {

    private static final String SMS_TEMPLATE_SAVE_STEP_NAME = "smsTemplateSaveStep";

    private final SmsTemplateProcessor smsTemplateProcessor;
    private final SmsTemplateWriter smsTemplateWriter;
    private final SmsTemplateReader smsTemplateReader;

    SmsTemplateStep(
            @NonNull final SmsTemplateProcessor smsTemplateProcessor,
            @NonNull final SmsTemplateWriter smsTemplateWriter,
            @NonNull final SmsTemplateReader smsTemplateReader) {
        this.smsTemplateProcessor = smsTemplateProcessor;
        this.smsTemplateWriter = smsTemplateWriter;
        this.smsTemplateReader = smsTemplateReader;
    }

    @Bean(SMS_TEMPLATE_SAVE_STEP_NAME)
    @JobScope
    public Step smsTemplateSaveStep(
            @Value("#{jobParameters[chunkSize]}") final Integer chunkSize,
            JobRepository jobRepository, JpaTransactionManager jpaTransactionManager
    ) {
        return new StepBuilder(SMS_TEMPLATE_SAVE_STEP_NAME, jobRepository)
                .<SmsTemplateEntryWithPayloadEntity, SmsTemplateWithPayloadsDetailDto>chunk(
                        chunkSize != null ? chunkSize : DEFAULT_CHUNK_SIZE,
                        jpaTransactionManager)
                .reader(smsTemplateReader.smsEnableTemplateReader())
                .processor(smsTemplateProcessor.getSmsTemplateProcessor())
                .writer(smsTemplateWriter.smsTemplateSaveWriter())
                .build();
    }
}
