package com.hmg.notification.integration.batch.notification.step.sms;

import com.hmg.notification.base.domain.sms.schedule.SmsMessageScheduleEntity;
import com.hmg.notification.base.domain.sms.schedule.model.dto.SmsMessageScheduleDetailDto;
import com.hmg.notification.integration.batch.notification.processor.sms.SmsScheduledMessageProcessor;
import com.hmg.notification.integration.batch.notification.reader.sms.SmsScheduledMessageReader;
import com.hmg.notification.integration.batch.notification.writer.sms.SmsScheduledMessageWriter;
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

import static com.hmg.notification.integration.batch.notification.job.SmsScheduledMessageJobConfiguration.DEFAULT_CHUNK_SIZE;

@Configuration
@Slf4j
public class SmsScheduledMessageStepConfiguration {

    private static final String SMS_SCHEDULED_MESSAGE_STEP_NAME = "smsScheduledMessageStep";

    private final SmsScheduledMessageReader smsScheduledMessageReader;
    private final SmsScheduledMessageProcessor smsScheduledMessageProcessor;
    private final SmsScheduledMessageWriter smsScheduledMessageWriter;

    SmsScheduledMessageStepConfiguration(
            @NonNull final SmsScheduledMessageReader smsScheduledMessageReader,
            @NonNull final SmsScheduledMessageProcessor smsScheduledMessageProcessor,
            @NonNull final SmsScheduledMessageWriter smsScheduledMessageWriter) {
        this.smsScheduledMessageReader = smsScheduledMessageReader;
        this.smsScheduledMessageProcessor = smsScheduledMessageProcessor;
        this.smsScheduledMessageWriter = smsScheduledMessageWriter;
    }

    @Bean(SMS_SCHEDULED_MESSAGE_STEP_NAME)
    @JobScope
    public Step smsScheduledMessageStep(
            @Value("#{jobParameters[chunkSize]}") final Integer chunkSize,
            JobRepository jobRepository, JpaTransactionManager jpaTransactionManager
    ) {
        return new StepBuilder(SMS_SCHEDULED_MESSAGE_STEP_NAME, jobRepository)
                .<SmsMessageScheduleEntity, SmsMessageScheduleDetailDto>chunk(
                        chunkSize != null ? chunkSize : DEFAULT_CHUNK_SIZE,
                        jpaTransactionManager)
                .reader(smsScheduledMessageReader.getScheduledMessages())
                .processor(smsScheduledMessageProcessor.handleScheduledMessages())
                .writer(smsScheduledMessageWriter.finishScheduledMessageWriter())
                .build();
    }
}
