package com.hmg.notification.integration.batch.notification.step.push;

import static com.hmg.notification.integration.batch.notification.job.PushScheduledMessageJobConfiguration.DEFAULT_CHUNK_SIZE;

import com.hmg.notification.base.domain.push.schedule.PushMessageScheduleEntity;
import com.hmg.notification.base.domain.push.schedule.model.dto.PushMessageScheduleDetailDto;
import com.hmg.notification.integration.batch.notification.processor.push.PushScheduledMessageProcessor;
import com.hmg.notification.integration.batch.notification.reader.push.PushScheduledMessageReader;
import com.hmg.notification.integration.batch.notification.writer.push.PushScheduledMessageWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;

@Configuration
@Slf4j
public class PushScheduledMessageStepConfiguration {

  private static final String PUSH_SCHEDULED_MESSAGE_STEP_NAME = "pushScheduledMessageStep";

  private final PushScheduledMessageReader pushScheduledMessageReader;
  private final PushScheduledMessageProcessor pushScheduledMessageProcessor;
  private final PushScheduledMessageWriter pushScheduledMessageWriter;

  PushScheduledMessageStepConfiguration(
      final PushScheduledMessageReader pushScheduledMessageReader,
      final PushScheduledMessageProcessor pushScheduledMessageProcessor,
      final PushScheduledMessageWriter pushScheduledMessageWriter
  ) {
    this.pushScheduledMessageReader = pushScheduledMessageReader;
    this.pushScheduledMessageProcessor = pushScheduledMessageProcessor;
    this.pushScheduledMessageWriter = pushScheduledMessageWriter;
  }

  @Bean(PUSH_SCHEDULED_MESSAGE_STEP_NAME)
  @JobScope
  public Step pushScheduledMessageStep(
      @Value("#{jobParameters[chunkSize]}") final Integer chunkSize,
      JobRepository jobRepository,
      JpaTransactionManager jpaTransactionManager
  ) {
    return new StepBuilder(PUSH_SCHEDULED_MESSAGE_STEP_NAME, jobRepository)
        .<PushMessageScheduleEntity, PushMessageScheduleDetailDto>chunk(
            chunkSize != null ? chunkSize : DEFAULT_CHUNK_SIZE,
            jpaTransactionManager)
        .reader(pushScheduledMessageReader.getPushScheduledMessages())
        .processor(pushScheduledMessageProcessor.handlePushScheduledMessages())
        .writer(pushScheduledMessageWriter.finishPushScheduledMessageWriter())
        .build();
  }
}
