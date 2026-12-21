package com.hmg.notification.integration.api.send.model.communication.push;

import com.hmg.notification.integration.api.send.model.communication.BulkSendReceiverRequest;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRequest;
import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.domain.send.push.PushDeviceIdSendEventTarget;
import com.hmg.notification.base.domain.send.push.PushSendEvent;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record BulkSendPushDeviceIdRequest(
    @Valid @Size(message = "[Request Body] number of recipients must be between 0 to 1000", max = 1000) List<Receiver> recipients,
    @Uuid(message = "[Request Body] {templateId} must be UUID") String templateId,
    @Uuid(message = "[Request Body] {recordId} must be UUID") String recordId,
    @DateTime(message = "[Request Body] {requestClosedAt} must be datetime") String requestClosedAt,
    @DateTime(message = "[Request Body] {submitClosedAt} must be datetime") String submitClosedAt,
    @Hidden Boolean dryRun) implements BulkSendRequest<PushDeviceIdSendEventTarget> {

  public record Receiver(
      @NotNull(message = "[Request Body] {deviceId} must be given")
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
      return PushDeviceIdSendEventTarget.builder()
          .productId(productId)
          .applicationId(applicationId)
          .recordEntryId(recordEntryId)
          .collectorId(collectorId)
          .recordSequence(recordSequence)
          .deviceId(deviceId)
          .parameters(parameters)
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
    return PushSendEvent.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .templateId(templateId != null ? UUID.fromString(templateId) : null)
        .publishedAt(publishedAt)
        .requestClosedAt(requestClosedAt != null ? ZonedDateTime.parse(requestClosedAt) : tomorrow)
        .submitClosedAt(submitClosedAt != null ? ZonedDateTime.parse(submitClosedAt) : tomorrow)
        .dryRun(dryRun)
        .build();
  }

  @Override
  public ScheduleEvent toScheduleEvent(UUID recordEntryId, UUID productId, UUID applicationId, String templateId, ZonedDateTime scheduledAt) {
    return null;
  }

  @Override
  public BulkSendRecordResponse toBulkSendRecordResponse(PushDeviceIdSendEventTarget sendEventTarget) {
    return BulkSendPushDeviceIdRecordResponse.builder()
        .bulkRecordNumber(BulkSendRecordResponse.buildBulkRecordNumber(sendEventTarget.collectorId(), sendEventTarget.recordSequence()))
        .deviceId(sendEventTarget.deviceId())
        .build();
  }
}
