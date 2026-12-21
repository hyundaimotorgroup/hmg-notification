package com.hmg.notification.integration.batch.notification.writer.push;

import com.hmg.notification.base.domain.push.schedule.model.dto.PushMessageScheduleDetailDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PushScheduledMessageWriter {

  @Bean
  @StepScope
  public ItemWriter<PushMessageScheduleDetailDto> finishPushScheduledMessageWriter() {
    return scheduleDetailDto ->
        log.info("[PushScheduledMessageWriter] Processed scheduled PUSH message. scheduleDetailDto({})", scheduleDetailDto);
  }
}
