package com.hmg.notification.integration.batch.billing.jobs.status.sms;

import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordVo;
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
public class SmsRecordStatusUpdateStepConfig {

  private static final String SMS_NHN_RECORD_STATUS_UPDATE_STEP_NAME = "SMS record status update step";

  @Bean
  public Step smsRecordStatusUpdateStep(
      final JobRepository jobRepository,
      final PlatformTransactionManager transactionManager,
      final ItemReader<SmsRecordVo> smsRecordAsRequestSubmittedReader,
      final ItemProcessor<SmsRecordVo, SmsRecordVo> smsRecordHistoryCheckProcessor,
      final JdbcBatchItemWriter<SmsRecordVo> smsRecordWriter) {
    return new StepBuilder(SMS_NHN_RECORD_STATUS_UPDATE_STEP_NAME, jobRepository)
        .<SmsRecordVo, SmsRecordVo>chunk(1000, transactionManager)
        .reader(smsRecordAsRequestSubmittedReader)
        .processor(smsRecordHistoryCheckProcessor)
        .writer(smsRecordWriter)
        .build();
  }

}
