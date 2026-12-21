package com.hmg.notification.backends.admin;

import com.hmg.notification.backends.admin.config.SesAdminProperties;
import com.hmg.notification.backends.admin.model.aws.email.EmailSecurityDnsAttributesDetailDto;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsSesClientFactory;
import java.util.regex.Pattern;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sesv2.model.CreateConfigurationSetEventDestinationRequest;
import software.amazon.awssdk.services.sesv2.model.CreateConfigurationSetRequest;
import software.amazon.awssdk.services.sesv2.model.CreateEmailIdentityRequest;
import software.amazon.awssdk.services.sesv2.model.DashboardOptions;
import software.amazon.awssdk.services.sesv2.model.DkimSigningAttributesOrigin;
import software.amazon.awssdk.services.sesv2.model.DkimStatus;
import software.amazon.awssdk.services.sesv2.model.EventType;
import software.amazon.awssdk.services.sesv2.model.FeatureStatus;
import software.amazon.awssdk.services.sesv2.model.GetConfigurationSetRequest;
import software.amazon.awssdk.services.sesv2.model.GetEmailIdentityRequest;
import software.amazon.awssdk.services.sesv2.model.GuardianOptions;
import software.amazon.awssdk.services.sesv2.model.IdentityType;
import software.amazon.awssdk.services.sesv2.model.MailFromDomainStatus;
import software.amazon.awssdk.services.sesv2.model.NotFoundException;
import software.amazon.awssdk.services.sesv2.model.PutEmailIdentityMailFromAttributesRequest;
import software.amazon.awssdk.services.sesv2.model.SesV2Exception;
import software.amazon.awssdk.services.sesv2.model.SnsDestination;
import software.amazon.awssdk.services.sesv2.model.Tag;

@Slf4j
@Component
@ConditionalOnBean(AwsSesClientFactory.class)
class AwsEmailAdminClient {

  private final AwsSesClientFactory sesClientFactory;
  private final String dkimPublicKey;
  private final String dkimPrivateKey;
  private final String dkimSelector;
  private final Pattern arnMatchPattern;
  private final String sesArnBuildTemplate;
  private final String snsArnBuildTemplate;
  private final String phase;
  private final Tag serviceTag;
  private final Tag envTag;
  // https://docs.aws.amazon.com/ses/latest/dg/mail-from.html#mail-from-set
  private final static String DEFAULT_SPF_DOMAIN_PREFIX = "hmg-notification-mailer-%s.%s";
  private final static String DEFAULT_SPF_MX_VALUE = "10 feedback-smtp.%s.amazonses.com";
  private final static String DEFAULT_SPF_TXT_VALUE = "v=spf1 include:amazonses.com ~all";
  private static final String DMARC_DOMAIN_PREFIX = "_dmarc.";
  private static final String DMARC_VALUE = "v=DMARC1; p=none;";
  private static final String EVENT_DESTINATION_NAME = "ses-feedback-loop";
  private static final String SNS_TOPIC_NAME = "ict-%s-hmg-notification-sns-std-%s";
  private static final String PRODUCT_ID_TAG_KEY = "HmgNotificationProductId";
  private static final String APPLICATION_ID_TAG_KEY = "HmgNotificationApplicationId";

  AwsEmailAdminClient(
      @NonNull final AwsSesClientFactory sesClientFactory,
      @NonNull final SesAdminProperties sesAdminProperties,
      final Environment environment,
      @Qualifier("awsAccountId") final String awsAccountId) {
    this.sesClientFactory = sesClientFactory;
    this.dkimPublicKey = sesAdminProperties.dkimPublicKey();
    this.dkimPrivateKey = sesAdminProperties.dkimPrivateKey();
    this.dkimSelector = sesAdminProperties.dkimSelector();
    this.arnMatchPattern = Pattern.compile("^arn:aws:ses:(?<region>[a-z0-9-]+):(?<accountId>[0-9]+):identity/(?<identity>.+)$");
    this.sesArnBuildTemplate = "arn:aws:ses:%s:%s:identity/%s";
    this.snsArnBuildTemplate = "arn:aws:sns:%s:%s:%s";
    final var profiles = environment.getActiveProfiles();
    if (ArrayUtils.isEmpty(profiles)) {
      throw AdminException.of("Failed to detect current environment; profiles is empty",
          ErrorType.ADMIN_INITIALIZATION_ERROR);
    }
    phase = getEnv(profiles);

    serviceTag = Tag.builder().key("Service").value("hmg-Notification").build();
    envTag = Tag.builder().key("Env").value(phase).build();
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

  private String buildIdentityArn(final Region region, final String accountId, final String identity) {
    return sesArnBuildTemplate.formatted(region.id(), accountId, identity);
  }

  private String buildMailFromDomain(final String baseDomain, final Region region) {
    return DEFAULT_SPF_DOMAIN_PREFIX.formatted(baseDomain, region.id());
  }

  EmailSecurityDnsAttributesDetailDto getSecurityDnsAttributes(final String arn) {
    final var matcher = arnMatchPattern.matcher(arn);
    if (!matcher.matches()) {
      throw AwsException.of("ARN is not given correctly", ErrorType.AWS_SES_REQUEST_BUILD_ERROR);
    }
    final var arnRegion = matcher.group("region");
    final var identity = matcher.group("identity");
    final var request = GetEmailIdentityRequest.builder()
        .emailIdentity(identity)
        .build();
      final var response = sesClientFactory.getClient(arn).getEmailIdentity(request);

    final var sdkHttpResponse = response.sdkHttpResponse();
    if (!sdkHttpResponse.isSuccessful()) {
      throw AdminException.of(
          "Failed to get identity; " + identity + "; " + sdkHttpResponse.statusText(),
          ErrorType.AWS_SES_GET_IDENTITY_ERROR);
    }

    final var mailFromDomainStatus = response.mailFromAttributes().mailFromDomainStatus();
    String spfRecord = mailFromDomainStatus == null
        ? buildMailFromDomain(identity, Region.of(arnRegion))
        : response.mailFromAttributes().mailFromDomain();
    final var spfReady = MailFromDomainStatus.SUCCESS == mailFromDomainStatus;
    final var spfMxValue = this.DEFAULT_SPF_MX_VALUE.formatted(arnRegion);

    final var dkimAttributes = response.dkimAttributes();
    final String dkimSelector;
    final String dkimPublicKey;
    if (dkimAttributes.signingAttributesOrigin().equals(DkimSigningAttributesOrigin.AWS_SES)) {
      dkimSelector = "Please check DKIM selector from AWS SES console";
      dkimPublicKey = "Please check DKIM public key from AWS SES console";
    } else {
      dkimSelector = this.dkimSelector;
      dkimPublicKey = this.dkimPublicKey;
    }
    final String dmarcDomain;
    final String dmarcValue;
    if (response.identityType().equals(IdentityType.EMAIL_ADDRESS)) {
      dmarcDomain = "Email identity is defined as email address";
      dmarcValue = "Email identity is defined as email address";
    } else {
      dmarcDomain = DMARC_DOMAIN_PREFIX + identity;
      dmarcValue = DMARC_VALUE;
    }
    return EmailSecurityDnsAttributesDetailDto.builder()
        .spfReady(spfReady)
        .spfDomain(spfRecord)
        .spfMxValue(spfMxValue)
        .spfTxtValue(DEFAULT_SPF_TXT_VALUE)
        .dkimReady(DkimStatus.SUCCESS == dkimAttributes.status())
        .dkimSelector(dkimSelector)
        .dkimPublicKey(dkimPublicKey)
        .dmarcDomain(dmarcDomain)
        .dmarcValue(dmarcValue)
        .build();
  }

  String getArn(final VendorPayer vendorPayer, final ApplicationRegion region, final String identity) {
    try {
        final var request = GetEmailIdentityRequest.builder()
            .emailIdentity(identity)
            .build();
        sesClientFactory.getClient(vendorPayer, region).getEmailIdentity(request);
      return buildIdentityArn(Region.of(region.getAwsForm()), vendorPayer.vendorId(), identity);
    } catch (SesV2Exception e) {
      throw AwsException.of("Failed to get identity; " + identity,
          ErrorType.AWS_SES_GET_IDENTITY_ERROR,
          e);
    }
  }

  String createIdentity(final VendorPayer vendorPayer, final ApplicationRegion region, final String identity) {
    try {
      final var request = CreateEmailIdentityRequest.builder()
          .emailIdentity(identity)
          .dkimSigningAttributes(builder -> builder.domainSigningPrivateKey(dkimPrivateKey)
              .domainSigningSelector(dkimSelector)
              .build())
          .tags(serviceTag, envTag)
          .build();
      sesClientFactory.getClient(vendorPayer, region).createEmailIdentity(request);
      return buildIdentityArn(
          Region.of(region.getAwsForm()),
          vendorPayer.vendorId(),
          identity);
    } catch (SesV2Exception e) {
      throw AwsException.of(
          "Failed to create new email identity; " + identity,
          ErrorType.AWS_SES_CREATE_IDENTITY_ERROR,
          e);

    }
  }

  boolean isConfigurationSetCreated(final EmailApplicationResult application) {
    try {
      final var request = GetConfigurationSetRequest.builder()
          .configurationSetName(application.applicationId().toString())
          .build();
      final var configurationSet = sesClientFactory.getClient(application.fromArn())
          .getConfigurationSet(request);
      return configurationSet != null;
    } catch (final NotFoundException e) {
      return false;
    } catch (final SesV2Exception e) {
      throw AwsException.of(ErrorType.AWS_SES_GET_CONFIGURATION_SET_ERROR, e);
    }
  }

  void createConfigurationSet(final EmailApplicationResult application) {
    try {
      final var createConfigurationSetRequest = CreateConfigurationSetRequest.builder()
          .configurationSetName(application.applicationId().toString())
          .vdmOptions(builder -> builder.dashboardOptions(DashboardOptions.builder()
                  .engagementMetrics(FeatureStatus.ENABLED)
                  .build())
              .guardianOptions(GuardianOptions.builder()
                  .optimizedSharedDelivery(FeatureStatus.ENABLED)
                  .build()))
          .reputationOptions(builder -> builder.reputationMetricsEnabled(true))
          .tags(
              serviceTag,
              envTag,
              Tag.builder()
                  .key(PRODUCT_ID_TAG_KEY)
                  .value(application.productId().toString())
                  .build(),
              Tag.builder()
                  .key(APPLICATION_ID_TAG_KEY)
                  .value(application.applicationId().toString())
                  .build())
          .build();
      sesClientFactory.getClient(application.fromArn())
          .createConfigurationSet(createConfigurationSetRequest);

      final var regionAcronym = application.applicationRegion().getAcronym();
      final var createEventDestinationRequest = CreateConfigurationSetEventDestinationRequest.builder()
          .eventDestinationName(EVENT_DESTINATION_NAME)
          .configurationSetName(application.applicationId().toString())
          .eventDestination(builder -> builder.snsDestination(SnsDestination.builder()
                  .topicArn(snsArnBuildTemplate.formatted(
                      application.vendorRegion().getAwsForm(),
                      application.vendorPayer().vendorId(),
                      SNS_TOPIC_NAME.formatted(phase, regionAcronym)))
                  .build())
              .enabled(true)
              .matchingEventTypes(
                  EventType.DELIVERY,
                  EventType.BOUNCE,
                  EventType.COMPLAINT,
                  EventType.RENDERING_FAILURE,
                  EventType.CLICK,
                  EventType.OPEN,
                  EventType.REJECT))
          .build();
      sesClientFactory.getClient(application.fromArn()).createConfigurationSetEventDestination(createEventDestinationRequest);
    } catch (SesV2Exception e) {
      throw AwsException.of(
          "Failed to create configuration set; " + application.applicationId(),
          ErrorType.AWS_SES_CREATE_CONFIGURATION_SET_ERROR,
          e);
    }
  }

  String putMailFrom(final String arn) {
    final var matcher = arnMatchPattern.matcher(arn);
    if (!matcher.matches()) {
      throw AwsException.of("ARN is not given correctly", ErrorType.AWS_SES_REQUEST_BUILD_ERROR);
    }
    final var arnRegion = matcher.group("region");
    final var accountId = matcher.group("accountId");
    final var identity = matcher.group("identity");
    final var region = Region.of(arnRegion);
    try {
      final var request = PutEmailIdentityMailFromAttributesRequest.builder()
          .emailIdentity(identity)
          .mailFromDomain(buildMailFromDomain(identity, region))
          .build();
      sesClientFactory.getClient(arn).putEmailIdentityMailFromAttributes(request);
      return buildIdentityArn(region, accountId, identity);
    } catch (SesV2Exception e) {
      throw AwsException.of("Failed to put MAIL_FROM; " + identity,
          ErrorType.AWS_SES_PUT_MAIL_FROM_ERROR,
          e);
    }
  }
}
