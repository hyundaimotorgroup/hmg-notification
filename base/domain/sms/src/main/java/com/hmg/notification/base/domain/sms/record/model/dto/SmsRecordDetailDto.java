package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordResult;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsRecordDetailDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequence,
    Integer recordId,
    Integer payloadId,
    UUID templateId,
    String billingKey,
    String templateName,
    SmsType type,
    SmsRecordStatusType status,
    String senderNumber,
    String recipientNumber,
    String optOutNumber,
    SmsOptOutType optOutType,
    Integer countryCode,
    String title,
    String body,
    List<Integer> attachmentIds,
    SmsDeliveryType deliveryType,
    Boolean ableToResend,
    SmsTargetType requestTarget,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime failedAt,
    String resultCode,
    String failedReason) implements SmsRecordResult {

}
