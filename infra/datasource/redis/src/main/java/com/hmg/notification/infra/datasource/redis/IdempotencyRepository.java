package com.hmg.notification.infra.datasource.redis;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class IdempotencyRepository {

  private static final long TTL_SECONDS = 300L;
  private static final String KEY_PREFIX = "idempotency";

  private final SimpleCacheRepository simpleCacheRepository;

  /**
   * idempotencyKey를 Redis에 등록한다. 키가 없으면(첫 요청) 저장하고 true 반환. 키가 이미 있으면(중복 요청) 저장하지 않고 false 반환. idempotencyKey가 null/blank이면 체크를 skip하고 true 반환.
   *
   * @param applicationType 채널 타입
   * @param productId       제품 ID
   * @param idempotencyKey  요청 측이 전달한 idempotency 키
   * @return 첫 요청이면 true, 중복 요청이면 false
   */
  public boolean tryAcquire(final ApplicationType applicationType, final UUID productId, final String idempotencyKey) {
    if (StringUtils.isBlank(idempotencyKey)) {
      return true;
    }

    final String key = String.format("%s:%s:%s:%s", KEY_PREFIX, applicationType, productId, idempotencyKey);
    final Boolean inserted = simpleCacheRepository.setIfAbsent(key, "1", TTL_SECONDS);
    return Boolean.TRUE.equals(inserted);
  }
}