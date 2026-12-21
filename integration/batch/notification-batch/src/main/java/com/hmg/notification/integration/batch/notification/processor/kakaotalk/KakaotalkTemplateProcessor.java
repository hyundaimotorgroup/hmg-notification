package com.hmg.notification.integration.batch.notification.processor.kakaotalk;

import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateEntity;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class KakaotalkTemplateProcessor {

    @Bean
    @StepScope
    public ItemProcessor<KakaotalkTemplateEntity, KakaotalkTemplateDetailDto> getKakaotalkTemplateProcessor() {
        return KakaotalkTemplateEntity::toDetailDto;
    }

}
