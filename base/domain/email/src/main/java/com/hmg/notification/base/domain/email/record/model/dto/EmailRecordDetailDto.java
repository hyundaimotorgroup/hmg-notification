package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordDetailDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequence,
    Integer recordId,
    UUID templateId,
    Integer payloadId,
    String templateName,
    String fromEmail,
    String fromName,
    String toEmail,
    String toName,
    String subject,
    String text,
    String html,
    String locale,
    EmailDeliveryType deliveryType,
    EmailRecordStatusType status,
    AwsSesNotificationType eventType,
    String awsMessageId,
    Long bulkRecordNumber,
    List<EmailRecordAttachmentDetailDto> attachments,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    ZonedDateTime openedAt,
    String failedReason,
    String resultCode,
    String primaryDeliveryFailedType,
    String secondaryDeliveryFailedType,
    Boolean ableToResend,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements EmailRecordResult {

}
