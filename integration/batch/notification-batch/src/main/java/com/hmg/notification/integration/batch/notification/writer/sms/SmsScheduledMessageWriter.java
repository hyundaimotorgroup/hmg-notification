package com.hmg.notification.integration.batch.notification.writer.sms;

import com.hmg.notification.base.domain.sms.schedule.model.dto.SmsMessageScheduleDetailDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SmsScheduledMessageWriter {

    @Bean
    @StepScope
    public ItemWriter<SmsMessageScheduleDetailDto> finishScheduledMessageWriter() {
        return scheduleDetailDto ->
                log.info("[SmsScheduledMessageWriter] Processed scheduled SMS message. scheduleDetailDto({})", scheduleDetailDto);
    }
}
