package com.hmg.notification.integration.batch.billing;

import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.validator.BillingBatchJobParameterValidator;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParametersValidator;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(BillingBatchProperties.class)
public class BillingJobConfig {

    @Bean
    @JobScope
    public BillingBatchJobParameter billingBatchJobParameter(
            @Value("#{jobParameters['datetime']}") final String datetime,
            @Value("#{jobParameters['timeUnit']}") final String timeUnit,
            final BillingBatchProperties billingBatchProperties) {
        return new BillingBatchJobParameter(datetime, timeUnit, billingBatchProperties.region());
    }

    @Bean
    public JobParametersValidator jobParametersValidator() {
        return new BillingBatchJobParameterValidator();
    }

  @Bean
  public Job billingJob(
      final JobRepository jobRepository,
      final JobParametersValidator jobParametersValidator,
      final Step smsRecordStatusUpdateStep,
      final Step smsBillingStep,
      final Step kakaotalkRecordStatusUpdateStep,
      final Step kakaotalkBillingStep,
      final Step billingAggregationStep) {
    return new JobBuilder("billing-job", jobRepository)
        .validator(jobParametersValidator)
        .start(smsRecordStatusUpdateStep)
        .next(smsBillingStep)
        .next(kakaotalkRecordStatusUpdateStep)
        .next(kakaotalkBillingStep)
        .next(billingAggregationStep)
        .build();
  }
}
