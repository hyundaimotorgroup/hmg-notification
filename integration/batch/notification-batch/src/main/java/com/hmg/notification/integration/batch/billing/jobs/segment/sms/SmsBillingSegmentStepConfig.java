package com.hmg.notification.integration.batch.billing.jobs.segment.sms;

import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVo;
import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordMeteringVo;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class SmsBillingSegmentStepConfig {

  static final String SMS_BILLING_SEGMENT_STEP_NAME = "SMS billing segment step";

  @Bean
  public Step smsBillingStep(
      final JobRepository jobRepository,
      final PlatformTransactionManager transactionManager,
      final ItemReader<SmsRecordMeteringVo> smsRecordReader,
      final ItemProcessor<SmsRecordMeteringVo, BillingSegmentVo> smsRecordBillingSegmentGenerateProcessor,
      final JdbcBatchItemWriter<BillingSegmentVo> billingSegmentWriter) {
    return new StepBuilder(SMS_BILLING_SEGMENT_STEP_NAME, jobRepository)
        .<SmsRecordMeteringVo, BillingSegmentVo>chunk(1000, transactionManager)
        .reader(smsRecordReader)
        .processor(smsRecordBillingSegmentGenerateProcessor)
        .writer(billingSegmentWriter)
        .build();
  }
}
