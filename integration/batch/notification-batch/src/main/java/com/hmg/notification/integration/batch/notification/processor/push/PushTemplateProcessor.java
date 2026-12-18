package com.hmg.notification.integration.batch.notification.processor.push;

import com.hmg.notification.base.domain.push.template.PushTemplateEntryWithPayloadsEntity;
import com.hmg.notification.base.domain.push.template.PushTemplateService;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateDetailDto;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class PushTemplateProcessor {

    @Bean
    @StepScope
    public ItemProcessor<PushTemplateEntryWithPayloadsEntity, PushTemplateDetailDto> toPushTemplatePayloadDetailDto() {
        return PushTemplateService::toDetailDto;
    }

}
