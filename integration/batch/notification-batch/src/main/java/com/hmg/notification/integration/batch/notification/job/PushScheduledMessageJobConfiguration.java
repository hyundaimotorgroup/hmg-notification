package com.hmg.notification.integration.batch.notification.job;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PushScheduledMessageJobConfiguration {

  public static final String JOB_NAME = "pushScheduledMessageJob";

  public static final int DEFAULT_CHUNK_SIZE = 100;

  @Bean
  public Job pushScheduledMessageJob(
      JobRepository jobRepository,
      Step pushScheduledMessageStep
  ) {
    return new JobBuilder(JOB_NAME, jobRepository)
        .start(pushScheduledMessageStep)
        .build();
  }

}
