package com.hmg.notification.integration.batch.billing.jobs.status.kakaotalk;

import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.integration.batch.billing.jobs.client.NhnKakaotalkClient;
import com.hmg.notification.integration.batch.billing.model.entity.KakaotalkRecordVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Strings;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class KakaotalkHistoryCheckProcessorConfig {

  @Bean
  @StepScope
  public ItemProcessor<KakaotalkRecordVo, KakaotalkRecordVo> kakaotalkRecordHistoryCheckProcessor(
      final NhnKakaotalkClient nhnKakaotalkClient) {
    return entity -> {
      if (entity.cspMessageId() == null || entity.cspRecipientSeq() == null) {
        return null;
      }
      try {
        final var history = nhnKakaotalkClient.getHistory(
            entity.cspMessageId(),
            entity.cspRecipientSeq());
        if (history != null) {
          if (Strings.CI.equals("1000", history.resultCode())) {
            return entity.updateAsDelivered(history);
          } else if (history.resultCode() != null){
            return entity.updateAsDeliveryFailed(history);
          }
        }
      } catch (final NhnCloudException e) {
        log.warn(e.getMessage(), e);
        return null;
      }
      return null;
    };
  }

}
