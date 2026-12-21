package com.hmg.notification.infra.datasource.redis;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class GlobalCacheRepository {

  private static final int MAX_COUNT = 100;

  final StringRedisTemplate primaryTemplate;
  final Map<String, StringRedisTemplate> otherTemplates;
  final ObjectMapper objectMapper;

  GlobalCacheRepository(
      @NonNull final StringRedisTemplate redisTemplate,
      @Qualifier("globalOtherRedisTemplates") @NonNull
      final Map<String, StringRedisTemplate> globalOtherRedisTemplates,
      final ObjectMapper objectMapper) {
    this.otherTemplates = globalOtherRedisTemplates;
    this.primaryTemplate = redisTemplate;
    this.objectMapper = objectMapper;
  }

  public void unlink(final String key) {
    primaryTemplate.unlink(key);
    otherTemplates.values().forEach(template -> template.unlink(key));
  }

  public void deleteByPattern(final String key) {
    Stream.concat(Stream.of(primaryTemplate), otherTemplates.values().stream())
        .forEach(template -> {
          var keys = getKeysByPattern(template, key);
          template.unlink(keys);
        });
  }

  public List<String> getKeysByPattern(StringRedisTemplate template, String pattern) {
    var scanOptions = ScanOptions.scanOptions().match(pattern).count(MAX_COUNT).build();
    var scanKeys = template.scan(scanOptions);

    var result = new ArrayList<String>();
    while (scanKeys.hasNext()) {
      var key = scanKeys.next();
      result.add(key);
    }
    scanKeys.close();

    return result;
  }

  public void save(String key, Object value) {
    try {
      String result = objectMapper.writeValueAsString(value);
      primaryTemplate.opsForValue().set(key, result);
      otherTemplates.values().forEach(template -> template.opsForValue().set(key, result));
    } catch (JacksonException e) {
      log.debug("Can't serialize this value key : {}, value : {}", key, value);
    }
  }

  public void save(String key, Object value, long ttl) {
    try {
      String result = objectMapper.writeValueAsString(value);
      if (ttl <= 0) {
        primaryTemplate.opsForValue().set(key, result);
        otherTemplates.values().forEach(template -> template.opsForValue().set(key, result));
      } else {
        primaryTemplate.opsForValue().set(key, result, ttl, TimeUnit.SECONDS);
        otherTemplates.values().forEach(template -> template.opsForValue().set(key, result, ttl, TimeUnit.SECONDS));
      }
    } catch (JacksonException e) {
      log.debug("Can't serialize this value key : {}, value : {}", key, value);
    }
  }
}
