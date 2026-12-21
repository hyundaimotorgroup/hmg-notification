package com.hmg.notification.base.web.auth.model;

import com.hmg.notification.base.common.api.enumerate.ApiActionType;
import com.hmg.notification.base.common.api.enumerate.ApiResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import lombok.NonNull;

public record HmgAdminAuthorityCode(
    NotificationType notificationType,
    ApiResourceType resource,
    ApiActionType action) {

  public HmgAdminAuthorityCode of(@NonNull final String code) {
    final var parts = code.split("_");
    return new HmgAdminAuthorityCode(
        NotificationType.valueOf(parts[1]),
        ApiResourceType.valueOf(parts[2]),
        ApiActionType.valueOf(parts[3]));
  }
}
