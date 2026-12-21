package com.hmg.notification.infra.datasource.redis.aop.cache;

import com.hmg.notification.infra.datasource.redis.GlobalCacheRepository;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.infra.datasource.redis.aop.cache.enumerate.EvictionMode;
import io.lettuce.core.RedisException;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@Aspect
public class RedisCacheAspect {

  private final GlobalCacheRepository globalCacheRepository;
  private final SimpleCacheRepository simpleCacheRepository;

  public RedisCacheAspect(
      @NonNull final GlobalCacheRepository globalCacheRepository,
      @NonNull final SimpleCacheRepository simpleCacheRepository) {
    this.globalCacheRepository = globalCacheRepository;
    this.simpleCacheRepository = simpleCacheRepository;
  }

  @Around("@annotation(com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable)")
  public Object around(final ProceedingJoinPoint joinPoint) throws Throwable {
    final var signature = (MethodSignature) joinPoint.getSignature();
    final var annotation = signature.getMethod().getAnnotation(RedisCacheable.class);
    final var returnType = annotation.returnType();
    final var method = signature.getMethod();

    final var parser = new SpelExpressionParser();
    final var context = new StandardEvaluationContext();

    for (int i = 0; i < method.getParameterCount(); i++) {
      context.setVariable(signature.getParameterNames()[i], joinPoint.getArgs()[i]);
    }

    final var key = parser.parseExpression(annotation.key()).getValue(context, String.class);
    if (!annotation.allEntries() && annotation.eviction() == EvictionMode.REFRESH) {
      final var result = joinPoint.proceed();

      if (annotation.global()) {
        deleteKeyGlobally(key);
      } else {
        deleteKey(key);
      }

      if (result != null) {
        if (annotation.global()) {
          putGlobalKeyValue(key, result, annotation.ttl());
        } else {
          putSingleKeyValue(key, result, annotation.ttl());
        }
      }
      return result;
    } else if (annotation.eviction() == EvictionMode.DROP) {
      joinPoint.proceed();

      if (annotation.allEntries()) {
        if (annotation.global()) {
          deleteKeyGloballyByPattern(key);
        } else {
          deleteKeyByPattern(key);
        }
      }

      if (annotation.global()) {
        deleteKeyGlobally(key);
      } else {
        deleteKey(key);
      }

      return null;
    }
    final var result = !annotation.allEntries() ?
        getSingleValue(key, returnType) :
        getMultipleValues(key, returnType);

    if (result != null || !annotation.readThrough()) {
      return result;
    }

    final var returnValue = joinPoint.proceed();

    if (returnValue != null && annotation.readThrough() && annotation.global()) {
      putGlobalKeyValue(key, returnValue, annotation.ttl());
    } else if (returnValue != null && annotation.readThrough()) {
      putSingleKeyValue(key, returnValue, annotation.ttl());
    }

    return returnValue;
  }

  private boolean deleteKey(final String key) {
    try {
      simpleCacheRepository.unlink(List.of(key));
    } catch (RedisException e) {
      log.warn("Failed to delete a key from redis regionally; {}", key, e);
      return false;
    }
    return true;
  }

  private boolean deleteKeyGlobally(final String key) {
    try {
      globalCacheRepository.unlink(key);
    } catch (RedisException | RedisConnectionFailureException e) {
      log.warn("Failed to delete a key from redis globally; {}", key, e);
      return false;
    }
    return true;
  }

  private boolean deleteKeyByPattern(final String pattern) {
    try {
      simpleCacheRepository.deleteByPattern(pattern);
    } catch (RedisException | RedisConnectionFailureException e) {
      log.warn("Failed to delete keys from redis regionally; {}", pattern, e);
      return false;
    }
    return true;
  }

  private boolean deleteKeyGloballyByPattern(final String pattern) {
    try {
      globalCacheRepository.deleteByPattern(pattern);
    } catch (RedisException | RedisConnectionFailureException e) {
      log.warn("Failed to delete keys from redis globally; {}", pattern, e);
      return false;
    }
    return true;
  }

  private void putSingleKeyValue(final String key, final Object value, final long ttl) {
    try {
      simpleCacheRepository.save(key, value, ttl);
    } catch (RedisException | RedisConnectionFailureException e) {
      log.warn("Failed to put key in redis regionally; {} - {} - {}", key, value, ttl);
    }
  }

  private void putGlobalKeyValue(final String key, final Object value, final long ttl) {
    try {
      globalCacheRepository.save(key, value, ttl);
    } catch (RedisException | RedisConnectionFailureException e) {
      log.warn("Failed to put key in redis globally; {} - {} - {}", key, value, ttl);
    }
  }

  private Object getSingleValue(final String key, final Class<?> returnType) {
    try {
      return simpleCacheRepository.get(key, returnType);
    } catch (RedisException | RedisConnectionFailureException e) {
      return null;
    }
  }

  private Object getMultipleValues(final String keyPrefix, final Class<?> returnType) {
    try {
      final var keys = simpleCacheRepository.getKeysByPattern(keyPrefix + "*");

      return simpleCacheRepository.multiGet(keys, returnType);
    } catch (RedisException | RedisConnectionFailureException e) {
      return null;
    }
  }
}

