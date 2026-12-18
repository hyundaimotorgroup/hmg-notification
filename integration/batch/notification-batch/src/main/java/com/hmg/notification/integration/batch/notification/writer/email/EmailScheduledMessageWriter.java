package com.hmg.notification.integration.batch.notification.writer.email;

import com.hmg.notification.base.domain.email.schedule.model.dto.EmailMessageScheduleDetailDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailScheduledMessageWriter {

    @Bean
    @StepScope
    public ItemWriter<EmailMessageScheduleDetailDto> finishEmailScheduledMessageWriter() {
        return scheduleDetailDto ->
                log.info("[EmailScheduledMessageWriter] Processed scheduled EMAIL message. scheduleDetailDto({})", scheduleDetailDto);
    }
}
