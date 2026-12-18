package com.hmg.notification.integration.batch.notification.processor.email;

import com.hmg.notification.base.domain.email.template.EmailTemplateEntryWithPayloadEntity;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryPayloadsDetailDto;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class EmailTemplateProcessor {

    @Bean
    @StepScope
    public ItemProcessor<EmailTemplateEntryWithPayloadEntity, EmailTemplateEntryPayloadsDetailDto> getEmailTemplateProcessor() {
        return EmailTemplateService::toDetailDto;
    }

}
