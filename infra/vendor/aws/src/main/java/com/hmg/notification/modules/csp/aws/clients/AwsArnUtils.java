package com.hmg.notification.modules.csp.aws.clients;

import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import software.amazon.awssdk.arns.Arn;

public class AwsArnUtils {

  public static final String ASSUME_ROLE_SESSION_NAME = "hmg-Notification-session";

  private static final String ASSUME_ROLE_PARTITION = "aws";
  private static final String ASSUME_ROLE_SERVICE = "iam";
  private static final String ASSUME_ROLE_RESOURCE = "role/HmgNotificationAccountRole";

  static Arn assumeRoleArn(final AwsPayerIdentity identity) {
    return Arn.builder()
        .partition(ASSUME_ROLE_PARTITION)
        .service(ASSUME_ROLE_SERVICE)
        .accountId(identity.accountId())
        .resource(ASSUME_ROLE_RESOURCE)
        .build();
  }

  public static Arn parseArn(final String arn) {
    try {
      if (arn == null || arn.isEmpty()) {
        throw AwsException.of(ErrorType.AWS_ARN_ILLEGAL_FORMAT_ERROR);
      }
      return Arn.fromString(arn);
    } catch (final IllegalArgumentException e) {
      throw AwsException.of(ErrorType.AWS_ARN_ILLEGAL_FORMAT_ERROR);
    }
  }

  public static String accountId(final Arn arn) {
    return arn.accountId()
        .orElseThrow(() -> AwsException.of(ErrorType.AWS_ARN_ILLEGAL_FORMAT_ERROR));
  }

  public static String region(final Arn arn) {
    return arn.region()
        .orElseThrow(() -> AwsException.of(ErrorType.AWS_ARN_ILLEGAL_FORMAT_ERROR));

  }
}
