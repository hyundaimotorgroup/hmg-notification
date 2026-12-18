package com.hmg.notification.integration.api.send.model.communication.push;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.domain.send.push.PushScheduleEvent;
import com.hmg.notification.base.domain.send.push.PushSendEvent;
import com.hmg.notification.base.domain.send.push.PushSendEventTarget;
import com.hmg.notification.integration.api.send.model.communication.BulkSendReceiverRequest;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRequest;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record BulkSendPushRequest(
    @Valid @Size(message = "[Request Body] number of recipients must be between 0 to 1000", max = 1000) List<Recipient> recipients,
    @Uuid(message = "[Request Body] {templateId} must be UUID") String templateId,
    @Uuid(message = "[Request Body] {recordId} must be UUID") String recordId,
    @DateTime(message = "[Request Body] {requestClosedAt} must be datetime") String requestClosedAt,
    @DateTime(message = "[Request Body] {submitClosedAt} must be datetime") String submitClosedAt,
    @DateTime(message = "[Request Body] {scheduledAt} must be datetime") String scheduledAt,
    @Hidden Boolean dryRun) implements BulkSendRequest<PushSendEventTarget> {

  public record Recipient(
      String deviceId,
      Map<@NotBlank(message = "[Request Body] key of {parameters} must be given") String,
          @NotNull(message = "[Request Body] value of {parameters} must be given") String> parameters) implements BulkSendReceiverRequest {

    public SendEventTarget toSendEventTarget(
        UUID productId,
        UUID applicationId,
        UUID recordEntryId,
        String billingKey,
        Long collectorId,
        Long recordSequence,
        ZonedDateTime requestedAt) {
      return PushSendEventTarget.builder()
          .productId(productId)
          .applicationId(applicationId)
          .recordEntryId(recordEntryId)
          .collectorId(collectorId)
          .recordSequence(recordSequence)
          .parameters(parameters)
          .deviceId(deviceId)
          .requestedAt(requestedAt)
          .build();
    }
  }

  public SendEvent toSendEvent(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      ZonedDateTime publishedAt) {
    var tomorrow = ZonedDateTime.now().plusDays(1);
    ZonedDateTime requestClosedAtDateTime;
    ZonedDateTime submitClosedAtDateTime;
    ZonedDateTime scheduledAtDateTime;

    if (scheduledAt != null) {
      requestClosedAtDateTime = requestClosedAt != null ? ZonedDateTime.parse(requestClosedAt) : ZonedDateTime.parse(scheduledAt);
      submitClosedAtDateTime = submitClosedAt != null ? ZonedDateTime.parse(submitClosedAt) : ZonedDateTime.parse(scheduledAt).plusDays(1);
      scheduledAtDateTime = ZonedDateTime.parse(scheduledAt).withSecond(0).withNano(0);

      if (scheduledAtDateTime.isBefore(ZonedDateTime.now())) {
        throw BulkSendException.of(ErrorType.BULK_SEND_SCHEDULE_TIME_ERROR.getMessage(), ErrorType.BULK_SEND_SCHEDULE_TIME_ERROR);
      }
    } else {
      requestClosedAtDateTime = requestClosedAt != null ? ZonedDateTime.parse(requestClosedAt) : tomorrow;
      submitClosedAtDateTime = submitClosedAt != null ? ZonedDateTime.parse(submitClosedAt) : tomorrow;
      scheduledAtDateTime = null;
    }

    return PushSendEvent.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .templateId(templateId != null ? UUID.fromString(templateId) : null)
        .publishedAt(publishedAt)
        .requestClosedAt(requestClosedAtDateTime)
        .submitClosedAt(submitClosedAtDateTime)
        .scheduledAt(scheduledAtDateTime)
        .dryRun(dryRun)
        .build();
  }

  @Override
  public ScheduleEvent toScheduleEvent(UUID recordEntryId, UUID productId, UUID applicationId, String templateId, ZonedDateTime scheduledAt) {
    return PushScheduleEvent.builder()
        .recordEntryId(recordEntryId)
        .productId(productId)
        .applicationId(applicationId)
        .templateId(templateId)
        .scheduledAt(scheduledAt)
        .build();
  }

  @Override
  public BulkSendRecordResponse toBulkSendRecordResponse(PushSendEventTarget sendEventTarget) {
    return BulkSendPushRecordResponse.builder()
        .bulkRecordNumber(BulkSendRecordResponse.buildBulkRecordNumber(sendEventTarget.collectorId(), sendEventTarget.recordSequence()))
        .deviceId(sendEventTarget.deviceId())
        .build();
  }
}
