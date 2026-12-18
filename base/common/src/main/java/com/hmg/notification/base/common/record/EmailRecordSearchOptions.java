package com.hmg.notification.base.common.record;

import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordSearchOptions(
    ZonedDateTime from,
    ZonedDateTime to,
    String recipient,
    String sender,
    UUID recordId,
    UUID templateId,
    String templateName,
    String status,
    AwsSesNotificationType eventType,
    int page,
    int size) {

}
