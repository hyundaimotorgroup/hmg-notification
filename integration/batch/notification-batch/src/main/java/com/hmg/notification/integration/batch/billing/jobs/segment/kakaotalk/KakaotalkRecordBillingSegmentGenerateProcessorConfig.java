package com.hmg.notification.integration.batch.billing.jobs.segment.kakaotalk;

import com.hmg.notification.integration.batch.billing.BillingBatchProperties;
import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVo;
import com.hmg.notification.integration.batch.billing.model.entity.KakaotalkRecordMeteringVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class KakaotalkRecordBillingSegmentGenerateProcessorConfig {

  @Bean
  @StepScope
  public ItemProcessor<KakaotalkRecordMeteringVo, BillingSegmentVo> kakaotalkRecordBillingSegmentGenerateProcessor(
      final BillingBatchJobParameter billingBatchJobParameter,
      final BillingBatchProperties billingBatchProperties) {

    return kakaotalkRecordEntity -> {
      if (kakaotalkRecordEntity.totalCount() == 0) {
        return null;
      }
      return BillingSegmentVo.of(
          kakaotalkRecordEntity,
          billingBatchProperties.region(),
          billingBatchJobParameter.datetimeAsSegment());
    };
  }

}
