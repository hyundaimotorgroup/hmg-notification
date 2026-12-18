package com.hmg.notification.infra.datasource.redis;

import static com.hmg.notification.base.common.utils.LambdaUtils.consume;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.hmg.notification.base.common.utils.LambdaUtils.LambdaTuple2;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SimpleCacheRepository {

  private static final int MAX_COUNT = 100;

  private final StringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper;


  SimpleCacheRepository(
      @NonNull final StringRedisTemplate redisTemplate,
      @NonNull final ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
  }

  public void save(String key, Object value) {
    try {
      String result = objectMapper.writeValueAsString(value);
      redisTemplate.opsForValue().set(key, result);
    } catch (JacksonException e) {
      log.debug("Can't serialize this value key : {}, value : {}", key, value);
    }
  }

  public void save(String key, Object value, long ttl) {
    try {
      String result = objectMapper.writeValueAsString(value);
      if (ttl <= 0) {
        redisTemplate.opsForValue().set(key, result);
      } else {
        redisTemplate.opsForValue().set(key, result, ttl, TimeUnit.SECONDS);
      }
    } catch (JacksonException e) {
      log.debug("Can't serialize this value key : {}, value : {}", key, value);
    }
  }

  public Boolean putIfAbsentHashWithTtl(String key, String field, Object value, Long ttlSeconds) {
    var result = redisTemplate.opsForHash().putIfAbsent(key, field, value);

    if (Boolean.TRUE.equals(result) && Objects.nonNull(ttlSeconds)) {
      redisTemplate.expire(key, ttlSeconds, TimeUnit.SECONDS);
    }

    return result;
  }

  public void putHashWithTtl(String key, String field, Object value, Long ttlSeconds) {
    redisTemplate.opsForHash().put(key, field, value);

    if (Objects.nonNull(ttlSeconds)) {
      redisTemplate.expire(key, ttlSeconds, TimeUnit.SECONDS);
    }
  }

  public Long incrementHashField(String key, String field, long delta, Long ttlSeconds) {
    Long result = redisTemplate.opsForHash().increment(key, field, delta);

    if (Objects.nonNull(ttlSeconds) && redisTemplate.getExpire(key, TimeUnit.SECONDS) == -1) {
      redisTemplate.expire(key, ttlSeconds, TimeUnit.SECONDS);
    }

    return result;
  }

  public String getHashField(String key, String field) {
    return Optional.ofNullable(redisTemplate.opsForHash().get(key, field))
        .map(Object::toString)
        .orElse(null);
  }

  public void saveAll(Stream<LambdaTuple2<String, String>> convertedStringData) {
    redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
      convertedStringData.forEach(consume(
          (key, value) -> connection.stringCommands().set(key.getBytes(), value.getBytes())));
      return null;
    });
  }

  public <T> T get(String key, Class<T> clazz) {
    String json = redisTemplate.opsForValue().get(key);

    if (StringUtils.isBlank(json)) {
      return null;
    }
    try {
      return objectMapper.readValue(json, clazz);
    } catch (JacksonException e) {
      log.debug("Can't deserialize this value key : {}", key);
      return null;
    }
  }

  public Boolean setIfAbsent(String key, String value, long ttlSeconds) {
    return redisTemplate.opsForValue().setIfAbsent(key, value, ttlSeconds, TimeUnit.SECONDS);
  }

  public void unlink(Collection<String> keys) {
    redisTemplate.unlink(keys);
  }

  public void deleteByPattern(String pattern) {
    var deletedKeys = getKeysByPattern(pattern);

    redisTemplate.unlink(deletedKeys);
  }

  public List<String> getKeysByPattern(String pattern) {
    var scanOptions = ScanOptions.scanOptions().match(pattern).count(MAX_COUNT).build();
    var scanKeys = redisTemplate.scan(scanOptions);

    var result = new ArrayList<String>();
    while (scanKeys.hasNext()) {
      var key = scanKeys.next();
      result.add(key);
    }
    scanKeys.close();

    return result;
  }

  public List<?> multiGet(Collection<String> keys, Class<?> returnType) {
    List<String> result = redisTemplate.opsForValue().multiGet(keys);

    if (result == null) {
      return null;
    }
    return result.stream()
        .map(value -> {
          try {
            return objectMapper.readValue(value, returnType);
          } catch (JacksonException e) {
            log.debug("Can't deserialize this value : {}", value);
            return null;
          }
        })
        .filter(Objects::nonNull)
        .toList();
  }
}
