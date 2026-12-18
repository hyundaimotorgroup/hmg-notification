package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.mail;

import java.util.List;

record AwsSesCommonHeaders(
    List<String> from,
    String date, // ex) Fri, 14 Mar 2025 03:55:41 +0000 (UTC)
    List<String> to,
    String messageId,
    String subject) {

}
