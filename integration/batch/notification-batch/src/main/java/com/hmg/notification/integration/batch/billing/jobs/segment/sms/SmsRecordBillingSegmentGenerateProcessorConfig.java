package com.hmg.notification.integration.batch.billing.jobs.segment.sms;

import com.hmg.notification.integration.batch.billing.BillingBatchProperties;
import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVo;
import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordMeteringVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class SmsRecordBillingSegmentGenerateProcessorConfig {

  @Bean
  @StepScope
  public ItemProcessor<SmsRecordMeteringVo, BillingSegmentVo> smsRecordBillingSegmentGenerateProcessor(
      final BillingBatchJobParameter billingBatchJobParameter,
      final BillingBatchProperties billingBatchProperties) {

    return smsRecordEntity -> {
      log.info("SMS billing segment processor; {}", smsRecordEntity);
      return BillingSegmentVo.of(
          smsRecordEntity,
          billingBatchProperties.region(),
          billingBatchJobParameter.datetimeAsSegment());
    };
  }

}
