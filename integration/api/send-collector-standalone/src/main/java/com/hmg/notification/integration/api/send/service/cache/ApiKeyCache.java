package com.hmg.notification.integration.api.send.service.cache;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.hmg.notification.integration.api.send.model.auth.CachedApiKey;
import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyResult;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ApiKeyCache {

  private final RedisTemplate<String, String> apiKeyRedisTemplate;
  private final ObjectMapper objectMapper;

  public ApiKeyCache(RedisTemplate<String, String> apiKeyRedisTemplate, ObjectMapper objectMapper) {
    this.apiKeyRedisTemplate = apiKeyRedisTemplate;
    this.objectMapper = objectMapper;
  }

  public ApiKeyResult get(UUID apiKey) {
    try {
      return objectMapper.readValue(apiKeyRedisTemplate.opsForValue().get("auth:" + apiKey), CachedApiKey.class);
    } catch (JacksonException e) {
      throw new RuntimeException(e);
    }
  }
}
