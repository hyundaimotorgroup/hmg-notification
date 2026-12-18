package com.hmg.notification.base.domain.admin.applications.email.model.dto;

import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailLocalPartResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailLocalPartDetailDto(
  UUID id,
  UUID applicationId,
  String localPart,
  String fromName,
  ZonedDateTime createdAt,
  String createdBy
) implements EmailLocalPartResult {

}
