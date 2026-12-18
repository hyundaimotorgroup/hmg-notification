package com.hmg.notification.backends.admin.model.application.push;

import com.hmg.notification.base.common.dto.admin.model.applications.push.UpdatePushPlatformApplicationApns;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import java.util.UUID;

public record UpdatePushPlatformApplicationApnsDto(
    UUID applicationId,
    String teamId,
    String bundleId,
    String signingKeyId,
    String signingKeyContent,
    Boolean sandbox) implements UpdatePushPlatformApplicationApns {

  public static UpdatePushPlatformApplicationApnsDto of(
      final String teamId,
      final String bundleId,
      final String signingKeyId,
      final String signingKeyContent,
      final Boolean sandbox) {
    if (checkIfCredentiaNotValid(teamId, bundleId, signingKeyId, signingKeyContent)) {
      return null;
    }
    return new UpdatePushPlatformApplicationApnsDto(
        null,
        teamId,
        bundleId,
        signingKeyId,
        signingKeyContent,
        sandbox);
  }

  public static UpdatePushPlatformApplicationApnsDto of(
      final UUID applicationId,
      final String teamId,
      final String bundleId,
      final String signingKeyId,
      final String signingKeyContent,
      final Boolean sandbox) {
    if (applicationId == null) {
      throw AdminException.of(
          "Application id is missing",
          ErrorType.PUSH_APPLICATION_UPDATING_ERROR);
    }
    if (checkIfCredentiaNotValid(teamId, bundleId, signingKeyId, signingKeyContent)) {
      throw AdminException.of(
          "All of teamId, bundleId, signingKeyId, signingKeyContent must be given",
          ErrorType.PUSH_APPLICATION_APNS_CREDENTIAL_ERROR);
    }
    return new UpdatePushPlatformApplicationApnsDto(
        applicationId,
        teamId,
        bundleId,
        signingKeyId,
        signingKeyContent,
        sandbox);
  }

  private static boolean checkIfCredentiaNotValid(
      String teamId,
      String bundleId,
      String signingKeyId,
      String signingKeyContent) {
    if (teamId == null || bundleId == null || signingKeyId == null || signingKeyContent == null) {
      if (teamId != null || bundleId != null || signingKeyId != null || signingKeyContent != null) {
        throw AdminException.of(
            "All of teamId, bundleId, signingKeyId, signingKeyContent must be given",
            ErrorType.PUSH_APPLICATION_APNS_CREDENTIAL_ERROR);
      }
      return true;
    }
    return false;
  }

}
