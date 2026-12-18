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
public enum VendorRegion {
  GLOBAL("", "", "", ""),
  KR("ap-northeast-2", "apnortheast2", "an2", "VENDOR_REGION:KR"),
  DE("eu-central-1", "eucentral1", "ec1", "VENDOR_REGION:EU"),
  US("us-west-2", "uswest2", "uw2", "VENDOR_REGION:NA"),
  BR("sa-east-1", "saeast1", "se1", "VENDOR_REGION:BR"),
  MX("sa-east-1", "saeast1", "se1", "VENDOR_REGION:MX"),
  IE("eu-west-1", "euwest1", "ew1", "VENDOR_REGION:IE"),
  JP("ap-northeast-1", "apnortheast1", "an1", "VENDOR_REGION:JP"),
  ;

  private final String awsForm;
  private final String profilePrefix;
  private final String acronym;
  private final String jiraLabel;

  public static VendorRegion getRegionOfProfilePrefix(final String profile) {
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

  public static VendorRegion fromAwsRegion(final String region) {
    for (final var value : values()) {
      if (Strings.CI.equals(region, value.awsForm)) {
        return value;
      }
    }

    throw AwsException.of(ErrorType.AWS_INVALID_REGION_ERROR);
  }
}
