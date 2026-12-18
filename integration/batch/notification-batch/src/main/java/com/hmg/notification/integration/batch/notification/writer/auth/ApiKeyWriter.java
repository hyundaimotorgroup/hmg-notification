package com.hmg.notification.integration.batch.notification.writer.auth;


import com.hmg.notification.base.common.utils.LambdaUtils.LambdaTuple2;
import com.hmg.notification.base.common.utils.ObjectMapperUtils;
import com.hmg.notification.base.domain.admin.product.model.dto.ApiKeyDetailDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import io.micrometer.common.util.StringUtils;
import lombok.NonNull;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import static com.hmg.notification.integration.batch.notification.job.ApiKeyCacheJobConfiguration.getApiKeyCacheKey;

@Component
public class ApiKeyWriter {

  private final SimpleCacheRepository simpleCacheRepository;

    ApiKeyWriter(@NonNull final SimpleCacheRepository simpleCacheRepository) {
        this.simpleCacheRepository = simpleCacheRepository;
    }

    @Bean
    @StepScope
    public ItemWriter<ApiKeyDetailDto> apiKeyCacheWriter() {
        return (apiKeys) -> {
            var result = apiKeys.getItems().stream()
                    .filter(ApiKeyDetailDto::enabled)
                    .map(apiKey -> {
                        final String key = getApiKeyCacheKey(apiKey.apiKey());
                        final String value = ObjectMapperUtils.serializedToString(apiKey);
                        return new LambdaTuple2<>(key, value);
                    })
                    .filter(item -> !StringUtils.isBlank(item.elem2()));
            simpleCacheRepository.saveAll(result);

            var keys = apiKeys.getItems().stream()
                    .filter(apiKey -> !apiKey.enabled())
                    .map(apiKey -> getApiKeyCacheKey(apiKey.apiKey()))
                    .toList();
            simpleCacheRepository.unlink(keys);
        };
    }
}
