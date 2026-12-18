package com.hmg.notification.integration.api.send.model.auth;

import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyResult;
import java.time.ZonedDateTime;
import java.util.UUID;

public record CachedApiKey(UUID apiKey,
                           UUID productId,
                           UUID applicationId,
                           Boolean enabled,
                           ZonedDateTime createdAt,
                           String createdBy,
                           ZonedDateTime updatedAt,
                           String updatedBy) implements ApiKeyResult {

}
