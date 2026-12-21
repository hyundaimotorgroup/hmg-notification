package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordResendTicket;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.domain.sms.record.RecordUniqueKey;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record CreateSmsRecordDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequence,
    Integer payloadId,
    UUID templateId,
    String billingKey,
    String templateName,
    String senderNumber,
    String optOutNumber,
    SmsOptOutType optOutType,
    Integer countryCode,
    String recipientNumber,
    SmsType type,
    SmsDeliveryType deliveryType,
    String title,
    String body,
    List<Integer> attachmentIds,
    SmsRecordStatusType status,
    SmsTargetType requestTarget,
    String requestId,
    Long recipientSeq,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    String failedReason,
    Boolean ableToResend,
    ZonedDateTime failedAt,
    Boolean dryRun) implements PhoneNumberBasedRecordIdentifier {

  public RecordUniqueKey getUniqueKey() {
    return entryId != null
        ? new RecordUniqueKey(entryId, collectorId, recordSequence)
        : null;
  }

  public static CreateSmsRecordDto of(final SmsRecordResendTicket ticket) {
    return new CreateSmsRecordDto(
        ticket.productId(),
        ticket.applicationId(),
        ticket.entryId(),
        ticket.collectorId(),
        ticket.recordSequence(),
        ticket.payloadId(),
        ticket.templateId(),
        ticket.billingKey(),
        ticket.templateName(),
        ticket.senderNumber(),
        ticket.optOutNumber(),
        ticket.optOutType(),
        ticket.countryCode(),
        ticket.recipientNumber(),
        ticket.type(),
        ticket.deliveryType(),
        ticket.title(),
        ticket.body(),
        ticket.attachmentIds(),
        SmsRecordStatusType.REQUEST_ACCEPTED,
        ticket.requestTarget(),
        null,
        null,
        ZonedDateTime.now(),
        null,
        null,
        null,
        null,
        ticket.dryRun()
    );
  }
}
