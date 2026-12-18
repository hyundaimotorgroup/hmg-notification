package com.hmg.notification.base.web.auth.config;

import com.hmg.notification.base.common.dto.admin.HmgAdminAuthProperties;
import com.hmg.notification.base.common.dto.admin.HmgNotificationProperties;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.service.AdminServiceInterface;
import com.hmg.notification.base.web.auth.config.filter.ApiKeyCheckFilter;
import com.hmg.notification.modules.csp.aws.AwsProperties;
import lombok.NonNull;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;

@Configuration
@EnableConfigurationProperties({HmgAdminAuthProperties.class, AwsProperties.class})
public class AuthConfiguration {

  @Bean
  public ApiKeyCheckFilter apiKeyCheckFilter(
      @NonNull final AdminServiceInterface adminService,
      @NonNull final AwsProperties awsProperties,
      @NonNull final HmgNotificationProperties hmgNotificationProperties,
      @NonNull final HmgAdminAuthProperties hmgAdminAuthProperties) {
    return new ApiKeyCheckFilter(
        adminService,
        hmgAdminAuthProperties.webHost(),
        regionOf(awsProperties.region()),
        hmgNotificationProperties,
        "/api/**");
  }

  private static ApplicationRegion regionOf(final String awsRegion) {
    if (Region.of(awsRegion) == Region.US_WEST_2) {
      return ApplicationRegion.NA;
    } else if (Region.of(awsRegion) == Region.EU_CENTRAL_1) {
      return ApplicationRegion.EU;
    } else {
      return ApplicationRegion.KR;
    }
  }
}