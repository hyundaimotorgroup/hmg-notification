package com.hmg.notification.backends.admin;

import com.hmg.notification.backends.admin.model.push.enumerate.PushPlatformType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplicationResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsSnsClientFactory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sns.model.CreatePlatformApplicationRequest;
import software.amazon.awssdk.services.sns.model.SnsException;

@Slf4j
@Component
@ConditionalOnBean(AwsSnsClientFactory.class)
class AwsPushAdminClient {

  private static final String TEAM_ID = "ApplePlatformTeamID";
  private static final String BUNDLE_ID = "ApplePlatformBundleID";
  private static final String PLATFORM_PRINCIPAL = "PlatformPrincipal";
  private static final String PLATFORM_CREDENTIAL = "PlatformCredential";
  private static final String ENABLED_ATTRIBUTE_NAME = "Enabled";

  private final AwsSnsClientFactory snsClientFactory;
  private final String accountId;
  private final String phase;

  AwsPushAdminClient(
      @NonNull final AwsSnsClientFactory snsClientFactory,
      @NonNull final String awsAccountId,
      final Environment environment) {
    this.snsClientFactory = snsClientFactory;
    this.accountId = awsAccountId;
    final var profiles = environment.getActiveProfiles();
    if (ArrayUtils.isEmpty(profiles)) {
      throw AdminException.of("Failed to detect current environment; profiles is empty",
          ErrorType.ADMIN_INITIALIZATION_ERROR);
    }
    phase = getEnv(profiles);
  }

  private static String getEnv(final String[] profiles) {
    for (final var profile : profiles) {
      if ("krlocal".equals(profile)) {
        return "dev";
      }
      final var prefix = ApplicationRegion.getRegionOfProfilePrefix(profile);
      if (prefix != null) {
        return StringUtils.right(profile, 3);
      }
    }
    throw AdminException.of("Failed to detect current environment; profiles is " + profiles,
        ErrorType.ADMIN_INITIALIZATION_ERROR);
  }

  String createApnsPlatformApplication(
      @NotBlank final PushApplicationResult application,
      @NotNull final Boolean sandbox,
      @NotBlank final String teamId,
      @NotBlank final String bundleId,
      @NotBlank final String signingKeyId,
      @NotBlank final String signingKeyContent)
      throws AwsException {
    final var name = generateName(
        application,
        sandbox ? PushPlatformType.APNS_SANDBOX : PushPlatformType.APNS);
    log.debug("Create APNS platform application info; name: {}", name);

    try {
      var request =
          CreatePlatformApplicationRequest.builder()
              .platform(sandbox ?
                  PushPlatformType.APNS_SANDBOX.name() :
                  PushPlatformType.APNS.name())
              .name(name)
              .attributes(Map.of(
                  TEAM_ID, teamId,
                  BUNDLE_ID, bundleId,
                  PLATFORM_PRINCIPAL, signingKeyId,
                  PLATFORM_CREDENTIAL, signingKeyContent))
              .build();
      var result = snsClientFactory.getClient(application.vendorPayer(), application.applicationRegion())
          .createPlatformApplication(request);
      log.debug("PlatformApplicationArn for APNS is created successfully; {}", name);
      return result.platformApplicationArn();
    } catch (SnsException e) {
      log.error("Failed to create PlatformApplicationArn; {}", name, e);
      throw AwsException.of("Failed to create APNS application", ErrorType.AWS_SNS_CLIENT_ERROR, e);
    }
  }

  String createGcmPlatformApplication(
      @NotBlank final PushApplicationResult application,
      @NotBlank final String serviceKeyJson) {
    final var name = generateName(application, PushPlatformType.GCM);
    log.debug("Create GCM platform application info; name: {}", name);

    try {
      var request =
          CreatePlatformApplicationRequest.builder()
              .platform(PushPlatformType.GCM.name())
              .name(name)
              .attributes(Map.of(PLATFORM_CREDENTIAL, serviceKeyJson))
              .build();
      var result = snsClientFactory.getClient(application.vendorPayer(), application.applicationRegion())
          .createPlatformApplication(request);
      log.debug("PlatformApplicationArn for GCM is created successfully; {}", name);
      return result.platformApplicationArn();
    } catch (SnsException e) {
      log.error("Failed to create PlatformApplicationArn; {}", name, e);
      throw AwsException.of("Failed to create gcm application", ErrorType.AWS_SNS_CLIENT_ERROR, e);
    }
  }

  void deletePlatformArn(
      @NotNull final PushApplicationResult application,
      @NotNull final PushPlatformType type) {
    snsClientFactory.getClient(
            application.vendorPayer(),
            application.applicationRegion())
        .deletePlatformApplication(builder -> builder.platformApplicationArn(generateArn(
            application,
            type)));
  }

  Boolean isPlatformApplicationEnabled(
      @NotNull final PushApplicationResult pushApplication,
      @NotNull final PushPlatformType type) {
    if (type == PushPlatformType.APNS || type == PushPlatformType.APNS_SANDBOX) {
      if (StringUtils.isBlank(pushApplication.apnsAwsPlatformApplicationArn())) {
        return false;
      }
    } else if (type == PushPlatformType.GCM) {
      if (StringUtils.isBlank(pushApplication.gcmAwsPlatformApplicationArn())) {
        return false;
      }
    } else {
      return false;
    }
    final var response = snsClientFactory.getClient(
            pushApplication.vendorPayer(),
            pushApplication.applicationRegion())
        .getPlatformApplicationAttributes(builder -> builder.platformApplicationArn(generateArn(
            pushApplication,
            type)));

    if (!response.hasAttributes()) {
      return false;
    }

    return BooleanUtils.toBoolean(response.attributes().get(ENABLED_ATTRIBUTE_NAME));
  }

  Boolean isPlatformApplicationEnabled(final String arn) {
    if (arn == null) {
      return false;
    }
    final var response = snsClientFactory.getClient(arn)
        .getPlatformApplicationAttributes(builder -> builder.platformApplicationArn(arn));

    if (!response.hasAttributes()) {
      return false;
    }

    return BooleanUtils.toBoolean(response.attributes().get(ENABLED_ATTRIBUTE_NAME));
  }

  public String generateName(final PushApplicationResult application, final PushPlatformType type) {
    return String.format(
        "ict-%s-hmg-notification-%s-%s-sns-%s",
        StringUtils.lowerCase(phase),
        application.applicationId().toString(),
        StringUtils.lowerCase(type.name()),
        StringUtils.lowerCase(application.applicationRegion().getAcronym()));
  }

  public String generateArn(final PushApplicationResult application, final PushPlatformType type) {
    return String.format(
        "arn:aws:sns:%s:%s:app/%s/%s",
        application.applicationRegion().getAwsForm(),
        accountId,
        StringUtils.upperCase(type.name()),
        generateName(application, type));
  }
}
