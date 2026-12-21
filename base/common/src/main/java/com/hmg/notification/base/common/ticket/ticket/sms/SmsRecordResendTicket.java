package com.hmg.notification.base.common.ticket.ticket.sms;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecord;
import com.hmg.notification.base.common.ticket.ticket.RecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.With;

public record SmsRecordResendTicket(
    @With Integer recordId,
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequence,
    Integer payloadId,
    UUID templateId,
    String billingKey,
    String templateName,
    SmsType type,
    String senderNumber,
    String recipientNumber,
    String optOutNumber,
    SmsOptOutType optOutType,
    Integer countryCode,
    SmsDeliveryType deliveryType,
    SmsTargetType requestTarget,
    @With SmsRecordStatusType status,
    @With String failedReason,
    @With String resultCode,
    @With Boolean ableToResend,
    @With String requestId,
    @With Long recipientSeq,
    String title,
    String body,
    List<Integer> attachmentIds,
    Boolean dryRun,
    ZonedDateTime submitClosedAt,
    @With Long retryCount) implements SmsRecord, RecordResendTicket {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.SMS_RECORD_RESEND;

  @Override
  public String getTopic(final DlqStepType step) {
    return TOPIC.getTopic(step);
  }

  @Override
  public UUID recordEntryId() {
    return entryId;
  }

  public static SmsRecordResendTicket of(final SmsRecord record, final UUID newEntryId, final Boolean dryRun, final ZonedDateTime submitClosedAt, final String billingKey) {
    return new SmsRecordResendTicket(
        record.recordId(),
        record.productId(),
        record.applicationId(),
        newEntryId,
        record.collectorId(),
        record.recordSequence(),
        record.payloadId(),
        record.templateId(),
        billingKey,
        record.templateName(),
        record.type(),
        record.senderNumber(),
        record.recipientNumber(),
        record.optOutNumber(),
        record.optOutType(),
        record.countryCode(),
        record.deliveryType(),
        record.requestTarget(),
        SmsRecordStatusType.REQUEST_ACCEPTED,
        null,
        null,
        null,
        null,
        null,
        record.title(),
        record.body(),
        record.attachmentIds(),
        dryRun,
        submitClosedAt,
        0L
    );
  }

  public SmsRecordResendTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }

}
