package com.hmg.notification.backends.admin.model.application.push;

import com.hmg.notification.base.common.dto.admin.model.applications.push.UpdatePushPlatformApplicationGcm;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import java.util.UUID;

public record UpdatePushPlatformApplicationGcmDto(
    UUID applicationId,
    String serviceKeyJson) implements UpdatePushPlatformApplicationGcm {

  public static UpdatePushPlatformApplicationGcmDto of(final String serviceKeyJson) {
    if (serviceKeyJson == null) {
      return null;
    }
    return new UpdatePushPlatformApplicationGcmDto(null, serviceKeyJson);
  }

  public static UpdatePushPlatformApplicationGcmDto of(
      final UUID applicationId,
      final String serviceKeyJson) {
    if (applicationId == null) {
      throw AdminException.of(
          "Application id is missing",
          ErrorType.PUSH_APPLICATION_UPDATING_ERROR);
    }
    if (serviceKeyJson == null) {
      throw AdminException.of(
          "serviceKeyJson must be given",
          ErrorType.PUSH_APPLICATION_GCM_CREDENTIAL_ERROR);
    }
    return new UpdatePushPlatformApplicationGcmDto(applicationId, serviceKeyJson);
  }

}
