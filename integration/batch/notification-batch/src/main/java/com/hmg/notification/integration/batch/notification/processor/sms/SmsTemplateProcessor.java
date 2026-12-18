package com.hmg.notification.integration.batch.notification.processor.sms;

import com.hmg.notification.base.domain.sms.template.SmsTemplateEntryWithPayloadEntity;
import com.hmg.notification.base.domain.sms.template.SmsTemplateService;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class SmsTemplateProcessor {

    @Bean
    @StepScope
    public ItemProcessor<SmsTemplateEntryWithPayloadEntity, SmsTemplateWithPayloadsDetailDto> getSmsTemplateProcessor() {
        return SmsTemplateService::toDetailDto;
    }
}
