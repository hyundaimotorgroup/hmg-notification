package com.hmg.notification.integration.batch.notification.processor.auth;

import com.hmg.notification.base.domain.admin.product.ApiKeyEntity;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.ApiKeyDetailDto;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyProcessor {

    @Bean
    @StepScope
    public ItemProcessor<ApiKeyEntity, ApiKeyDetailDto> apiKeyConvertProcessor() {
        return ProductService::toDetailDto;
    }

}
