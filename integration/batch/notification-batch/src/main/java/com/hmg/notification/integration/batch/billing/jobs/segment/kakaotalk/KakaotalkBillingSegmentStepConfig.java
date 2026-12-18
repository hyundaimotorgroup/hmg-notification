package com.hmg.notification.integration.batch.billing.jobs.segment.kakaotalk;

import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVo;
import com.hmg.notification.integration.batch.billing.model.entity.KakaotalkRecordMeteringVo;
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
public class KakaotalkBillingSegmentStepConfig {

  static final String KAKAOTALK_BILLING_SEGMENT_STEP_NAME = "Kakaotalk billing segment step";

  @Bean
  public Step kakaotalkBillingStep(
      final JobRepository jobRepository,
      final PlatformTransactionManager transactionManager,
      final ItemReader<KakaotalkRecordMeteringVo> kakaotalkRecordReader,
      final ItemProcessor<KakaotalkRecordMeteringVo, BillingSegmentVo> kakaotalkRecordBillingSegmentGenerateProcessor,
      final JdbcBatchItemWriter<BillingSegmentVo> billingSegmentWriter) {
    return new StepBuilder(KAKAOTALK_BILLING_SEGMENT_STEP_NAME, jobRepository)
        .<KakaotalkRecordMeteringVo, BillingSegmentVo>chunk(1000, transactionManager)
        .reader(kakaotalkRecordReader)
        .processor(kakaotalkRecordBillingSegmentGenerateProcessor)
        .writer(billingSegmentWriter)
        .build();
  }
}
