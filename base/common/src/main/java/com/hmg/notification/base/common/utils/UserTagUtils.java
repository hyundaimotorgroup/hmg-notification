package com.hmg.notification.base.common.utils;

import com.hmg.notification.base.common.dto.admin.UserTag;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UserTagUtils {

  private UserTagUtils() {}

  private static final Pattern USER_TAG_PATTERN = Pattern.compile(
      "^(?<productId>[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})" +
          "_(?<region>[A-Za-z]+)" +
          "_(?<sector>.+)$"
  );

  public static UserTag parse(String tag) {
    Matcher matcher = USER_TAG_PATTERN.matcher(tag);

    if (!matcher.matches())
      return null;

    return UserTag.builder()
        .productId(UUID.fromString(matcher.group("productId")))
        .region(matcher.group("region"))
        .sector(matcher.group("sector"))
        .build();
  }

  public static boolean isValid(String tag) {
    return USER_TAG_PATTERN.matcher(tag).matches();
  }
}
