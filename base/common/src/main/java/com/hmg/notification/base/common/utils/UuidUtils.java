package com.hmg.notification.base.common.utils;

import java.nio.ByteBuffer;
import java.util.UUID;
import java.util.regex.Pattern;

public final class UuidUtils {

  private static final Pattern UUID_REGEX_PATTERN = Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");

  private UuidUtils() {}

  public static UUID byteArrayToUuid(byte[] bytes) {
    ByteBuffer bb = ByteBuffer.wrap(bytes);
    long mostSigBits = bb.getLong();
    long leastSigBits = bb.getLong();
    return new UUID(mostSigBits, leastSigBits);
  }

  public static boolean checkUuidType(String str) {
    return UUID_REGEX_PATTERN.matcher(str).matches();
  }
}
