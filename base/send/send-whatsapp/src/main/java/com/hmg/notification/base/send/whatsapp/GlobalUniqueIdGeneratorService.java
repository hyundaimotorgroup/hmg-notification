package com.hmg.notification.base.send.whatsapp;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import java.util.UUID;
import lombok.NonNull;
import org.springframework.stereotype.Service;

@Service
public class GlobalUniqueIdGeneratorService {

  private static final Long TTL_SECONDS = 60L * 60L * 24L * 30L; // 30 days
  private static final String GLOBAL_UNIQUE_ID_KEY_FORMAT = "global_unique_id:%s:%s";
  private static final String MAX_ID_FIELD = "current_max_id";

  final SimpleCacheRepository simpleCacheRepository;

  public GlobalUniqueIdGeneratorService(@NonNull final SimpleCacheRepository simpleCacheRepository) {
    this.simpleCacheRepository = simpleCacheRepository;
  }

  public Long getAndIncreaseGlobalUniqueId(
      final NotificationType notificationType,
      final UUID recordId) {
    final var key = String.format(
        GLOBAL_UNIQUE_ID_KEY_FORMAT,
        notificationType.name(),
        recordId.toString());
    return simpleCacheRepository.incrementHashField(key, MAX_ID_FIELD, 1L, TTL_SECONDS);
  }

}
