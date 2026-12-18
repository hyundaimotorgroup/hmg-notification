package com.hmg.notification.backends.admin;

import com.hmg.notification.backends.admin.config.SesAdminProperties;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsPinpointClientFactory;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.CreateConfigurationSetRequest;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.CreateEventDestinationRequest;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.DescribeConfigurationSetsRequest;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.DescribePoolsRequest;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.EventType;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.PinpointSmsVoiceV2Exception;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.PoolFilter;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.ResourceNotFoundException;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.SnsDestination;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.Tag;

@Slf4j
@Component
@ConditionalOnBean(AwsPinpointClientFactory.class)
class AwsSmsAdminClient {

  private final AwsPinpointClientFactory pinpointClientFactory;
  private final String snsArnBuildTemplate;
  private final String phase;
  private final Tag serviceTag;
  private final Tag envTag;
  // https://docs.aws.amazon.com/ses/latest/dg/mail-from.html#mail-from-set
  private static final String EVENT_DESTINATION_NAME = "eum-feedback-loop";
  private static final String SNS_TOPIC_NAME = "ict-%s-hmg-notification-eum-feedback-std-%s";
  private static final String PRODUCT_ID_TAG_KEY = "HmgNotificationProductId";
  private static final String APPLICATION_ID_TAG_KEY = "HmgNotificationApplicationId";

  AwsSmsAdminClient(
      @NonNull final AwsPinpointClientFactory pinpointClientFactory,
      @NonNull final SesAdminProperties sesAdminProperties,
      final Environment environment,
      @Qualifier("awsAccountId") final String awsAccountId) {
    this.pinpointClientFactory = pinpointClientFactory;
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

  String getArn(final VendorPayer vendorPayer, final ApplicationRegion region, final String phonePool) {
    try {
      final var request = DescribePoolsRequest.builder()
          .maxResults(1)
          .filters(List.of(PoolFilter.builder().name(phonePool).build()))
          .build();
      final var response = pinpointClientFactory.getClient(vendorPayer, region).describePools(request);
      return response.pools().getFirst().poolArn();
    } catch (PinpointSmsVoiceV2Exception | NullPointerException e) {
      throw AwsException.of("Failed to get identity; " + phonePool,
          ErrorType.AWS_SES_GET_IDENTITY_ERROR,
          e);
    }
  }

  boolean isConfigurationSetCreated(final SmsApplicationResult application) {
    try {
      final var request = DescribeConfigurationSetsRequest.builder()
          .maxResults(1)
          .configurationSetNames(List.of(application.applicationId().toString()))
          .build();
      final var configurationSets = pinpointClientFactory.getClient(application.awsResourceName())
          .describeConfigurationSets(request);
      return !configurationSets.configurationSets().isEmpty();
    } catch (final ResourceNotFoundException | NullPointerException e) {
      return false;
    } catch (final PinpointSmsVoiceV2Exception e) {
      throw AwsException.of(ErrorType.AWS_SES_GET_CONFIGURATION_SET_ERROR, e);
    }
  }

  void createConfigurationSet(
      final SmsApplicationResult application) {
    try {
      final var createConfigurationSetRequest = CreateConfigurationSetRequest.builder()
          .configurationSetName(application.applicationId().toString())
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
      pinpointClientFactory.getClient(application.awsResourceName())
          .createConfigurationSet(createConfigurationSetRequest);

      final var regionAcronym = application.applicationRegion().getAcronym();
      final var createEventDestinationRequest = CreateEventDestinationRequest.builder()
          .eventDestinationName(EVENT_DESTINATION_NAME)
          .configurationSetName(application.applicationId().toString())
          .snsDestination(SnsDestination.builder()
              .topicArn(snsArnBuildTemplate.formatted(
                  application.vendorRegion().getAwsForm(),
                  application.vendorPayer().vendorId(),
                  SNS_TOPIC_NAME.formatted(phase, regionAcronym)))
              .build())
          .matchingEventTypes(EventType.ALL)
          .build();
      pinpointClientFactory.getClient(application.awsResourceName())
          .createEventDestination(createEventDestinationRequest);
    } catch (final PinpointSmsVoiceV2Exception e) {
      throw AwsException.of(
          "Failed to create configuration set; " + application.applicationId(),
          ErrorType.AWS_SES_CREATE_CONFIGURATION_SET_ERROR,
          e);
    }
  }

}
