package com.hmg.notification.integration.batch.notification.step.email;

import com.hmg.notification.base.domain.email.schedule.EmailMessageScheduleEntity;
import com.hmg.notification.base.domain.email.schedule.model.dto.EmailMessageScheduleDetailDto;
import com.hmg.notification.integration.batch.notification.processor.email.EmailScheduledMessageProcessor;
import com.hmg.notification.integration.batch.notification.reader.email.EmailScheduledMessageReader;
import com.hmg.notification.integration.batch.notification.writer.email.EmailScheduledMessageWriter;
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
public class EmailScheduledMessageStepConfiguration {

    private static final String EMAIL_SCHEDULED_MESSAGE_STEP_NAME = "emailScheduledMessageStep";

    private final EmailScheduledMessageReader emailScheduledMessageReader;
    private final EmailScheduledMessageProcessor emailScheduledMessageProcessor;
    private final EmailScheduledMessageWriter emailScheduledMessageWriter;

    EmailScheduledMessageStepConfiguration(
            @NonNull final EmailScheduledMessageReader emailScheduledMessageReader,
            @NonNull final EmailScheduledMessageProcessor emailScheduledMessageProcessor,
            @NonNull final EmailScheduledMessageWriter emailScheduledMessageWriter) {
        this.emailScheduledMessageReader = emailScheduledMessageReader;
        this.emailScheduledMessageProcessor = emailScheduledMessageProcessor;
        this.emailScheduledMessageWriter = emailScheduledMessageWriter;
    }

    @Bean(EMAIL_SCHEDULED_MESSAGE_STEP_NAME)
    @JobScope
    public Step emailScheduledMessageStep(
            @Value("#{jobParameters[chunkSize]}") final Integer chunkSize,
            JobRepository jobRepository, JpaTransactionManager jpaTransactionManager
    ) {
        return new StepBuilder(EMAIL_SCHEDULED_MESSAGE_STEP_NAME, jobRepository)
                .<EmailMessageScheduleEntity, EmailMessageScheduleDetailDto>chunk(
                        chunkSize != null ? chunkSize : DEFAULT_CHUNK_SIZE,
                        jpaTransactionManager)
                .reader(emailScheduledMessageReader.getEmailScheduledMessages())
                .processor(emailScheduledMessageProcessor.handleEmailScheduledMessages())
                .writer(emailScheduledMessageWriter.finishEmailScheduledMessageWriter())
                .build();
    }
}
