package com.hmg.notification.base.common.utils;

import java.util.UUID;

public final class SafeNullUtils {

  private SafeNullUtils() {}

  public static String safeToString(Object value) {
    if (value == null) {
      return null;
    }

    return value.toString();
  }

  public static UUID safeFromUuid(String value) {
    if (value == null)
      return null;
    return UUID.fromString(value);
  }
}
