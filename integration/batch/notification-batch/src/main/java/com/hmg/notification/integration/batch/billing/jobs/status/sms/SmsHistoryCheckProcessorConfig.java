package com.hmg.notification.integration.batch.billing.jobs.status.sms;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.integration.batch.billing.jobs.client.NhnSmsClient;
import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Strings;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class SmsHistoryCheckProcessorConfig {

  @Bean
  @StepScope
  public ItemProcessor<SmsRecordVo, SmsRecordVo> smsRecordHistoryCheckProcessor(
      final NhnSmsClient nhnSmsClient) {
    return entity -> {
      if (entity.cspMessageId() == null || entity.cspRecipientSeq() == null) {
        return null;
      }
      if (entity.requestTarget() == SmsTargetType.NHN) {
        try {
          final var history = nhnSmsClient.getHistory(
              entity.type(),
              entity.cspMessageId(),
              entity.cspRecipientSeq());
          if (history != null) {
            if (Strings.CI.equals("1000", history.resultCode())) {
              return entity.updateAsDelivered(history);
            } else if (history.resultCode() != null) {
              return entity.updateAsDeliveryFailed(history);
            }
          }
        } catch (final NhnCloudException e) {
          log.warn(e.getMessage(), e);
          return null;
        }
      }
      return null;
    };
  }

}
