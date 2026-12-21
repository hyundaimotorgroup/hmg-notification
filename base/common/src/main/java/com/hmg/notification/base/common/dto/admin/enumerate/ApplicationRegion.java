package com.hmg.notification.base.common.dto.admin.enumerate;

import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ApplicationRegion {
  KR("ap-northeast-2", "apnortheast2", "an2", "REGION:KR"),
  EU("eu-central-1", "eucentral1", "ec1", "REGION:EU"),
  NA("us-west-2", "uswest2", "uw2", "REGION:NA");

  private final String awsForm;
  private final String profilePrefix;
  private final String acronym;
  private final String jiraLabel;

  public static ApplicationRegion getRegionOfProfilePrefix(final String profile) {
    if ("krlocal".equals(profile)) {
      return KR;
    }
    for (final var value : values()) {
      if (StringUtils.startsWith(profile, value.profilePrefix)) {
        return value;
      }
    }
    return null;
  }

  public static ApplicationRegion fromAwsRegion(final String region) {
    for (final var value : values()) {
      if (Strings.CI.equals(region, value.awsForm)) {
        return value;
      }
    }

    throw AwsException.of(ErrorType.AWS_INVALID_REGION_ERROR);
  }
}
