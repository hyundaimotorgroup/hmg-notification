package com.hmg.notification.integration.batch.billing.jobs.status.kakaotalk;

import com.hmg.notification.integration.batch.billing.model.entity.KakaotalkRecordVo;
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
public class KakaotalkRecordStatusUpdateStepConfig {

  private static final String KAKAOTALK_NHN_RECORD_STATUS_UPDATE_STEP_NAME = "Kakaotalk record status update step";

  @Bean
  public Step kakaotalkRecordStatusUpdateStep(
      final JobRepository jobRepository,
      final PlatformTransactionManager transactionManager,
      final ItemReader<KakaotalkRecordVo> kakaotalkRecordAsRequestSubmittedReader,
      final ItemProcessor<KakaotalkRecordVo, KakaotalkRecordVo> kakaotalkRecordHistoryCheckProcessor,
      final ItemWriter<KakaotalkRecordVo> kakaotalkRecordWriter) {
    return new StepBuilder(KAKAOTALK_NHN_RECORD_STATUS_UPDATE_STEP_NAME, jobRepository)
        .<KakaotalkRecordVo, KakaotalkRecordVo>chunk(1000, transactionManager)
        .reader(kakaotalkRecordAsRequestSubmittedReader)
        .processor(kakaotalkRecordHistoryCheckProcessor)
        .writer(kakaotalkRecordWriter)
        .build();
  }

}
