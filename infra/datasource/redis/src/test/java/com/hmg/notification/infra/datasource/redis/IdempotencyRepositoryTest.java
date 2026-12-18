package com.hmg.notification.infra.datasource.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdempotencyRepositoryTest {

  private final SimpleCacheRepository simpleCacheRepository = mock(SimpleCacheRepository.class);
  private final IdempotencyRepository idempotencyRepository = new IdempotencyRepository(simpleCacheRepository);

  @Test
  void tryAcquire_returns_true_when_redis_stores_key_successfully() {
    when(simpleCacheRepository.setIfAbsent(anyString(), anyString(), anyLong())).thenReturn(true);

    final var result = idempotencyRepository.tryAcquire(ApplicationType.RCS, UUID.randomUUID(), "my-key");

    assertThat(result).isTrue();
  }

  @Test
  void tryAcquire_returns_false_when_key_already_exists_in_redis() {
    when(simpleCacheRepository.setIfAbsent(anyString(), anyString(), anyLong())).thenReturn(false);

    final var result = idempotencyRepository.tryAcquire(ApplicationType.RCS, UUID.randomUUID(), "my-key");

    assertThat(result).isFalse();
  }

  @Test
  void tryAcquire_returns_false_when_redis_returns_null() {
    when(simpleCacheRepository.setIfAbsent(anyString(), anyString(), anyLong())).thenReturn(null);

    final var result = idempotencyRepository.tryAcquire(ApplicationType.RCS, UUID.randomUUID(), "my-key");

    assertThat(result).isFalse();
  }

  @Test
  void tryAcquire_calls_redis_with_correct_key_format() {
    final var productId = UUID.randomUUID();
    when(simpleCacheRepository.setIfAbsent(anyString(), anyString(), anyLong())).thenReturn(true);

    idempotencyRepository.tryAcquire(ApplicationType.WHATSAPP, productId, "test-key");

    final String expectedKey = "idempotency:WHATSAPP:" + productId + ":test-key";
    verify(simpleCacheRepository).setIfAbsent(eq(expectedKey), eq("1"), eq(300L));
  }
  
}