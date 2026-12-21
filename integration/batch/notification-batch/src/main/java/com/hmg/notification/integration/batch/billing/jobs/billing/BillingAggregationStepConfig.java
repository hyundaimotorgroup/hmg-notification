package com.hmg.notification.integration.batch.billing.jobs.billing;

import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVoKey;
import com.hmg.notification.integration.batch.billing.model.entity.BillingVo;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BillingAggregationStepConfig {

  private static final String BILLING_AGGREGATION_STEP = "billing aggregation step";

  @Bean
  public Step billingAggregationStep(
      final JobRepository jobRepository,
      final PlatformTransactionManager transactionManager,
      final ItemReader<BillingSegmentVoKey> billingSegmentUniqueKeyReader,
      final ItemProcessor<BillingSegmentVoKey, BillingVo> billingAggregationProcessor,
      final ItemWriter<BillingVo> billingAggregationWriter) {
    return new StepBuilder(BILLING_AGGREGATION_STEP, jobRepository)
        .<BillingSegmentVoKey, BillingVo>chunk(1000, transactionManager)
        .reader(billingSegmentUniqueKeyReader)
        .processor(billingAggregationProcessor)
        .writer(billingAggregationWriter)
        .build();
  }

}
