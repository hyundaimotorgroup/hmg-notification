package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.mail;

import jakarta.validation.constraints.NotBlank;
import java.time.ZonedDateTime;
import java.util.List;

public record AwsSesMail(
    ZonedDateTime timestamp,
    @NotBlank(message = "[Request Body] {mail.messageId} must be given") String messageId,
    String source,
    String sourceArn,
    String sourceIp,
    String sendingAccountId,
    String callerIdentity,
    List<String> destination,
    Boolean headersTruncated,
    List<AwsSesHeader> headers,
    AwsSesCommonHeaders commonHeaders) {

}
