package com.hmg.notification.base.domain.admin.product.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.model.product.FullyQualifiedApiKeyResult;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;

public record FullyQualifiedApiKeyDetailDto(
    UUID apiKey,
    UUID productId,
    UUID applicationId,
    ApplicationRegion region,
    ApplicationType applicationType,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements FullyQualifiedApiKeyResult {

  public FullyQualifiedApiKeyDetailDto(
      final UUID apiKey,
      final UUID productId,
      final UUID applicationId,
      final ApplicationRegion region,
      final String applicationType,
      final Boolean enabled,
      final ZonedDateTime createdAt,
      final String createdBy,
      final ZonedDateTime updatedAt,
      final String updatedBy) {
    this(apiKey, productId, applicationId, region, EnumUtils.getEnumIgnoreCase(ApplicationType.class, applicationType, null), enabled, createdAt, createdBy, updatedAt, updatedBy);
  }

}
