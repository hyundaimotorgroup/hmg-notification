package com.hmg.notification.integration.api.send.model.communication.email;

import com.hmg.notification.integration.api.send.model.communication.BulkSendReceiverRequest;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRequest;
import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.domain.send.email.EmailScheduleEvent;
import com.hmg.notification.base.domain.send.email.EmailSendEvent;
import com.hmg.notification.base.domain.send.email.EmailSendEventTarget;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record BulkSendEmailRequest(
    @Valid @Size(message = "[Request Body] number of recipients must be between 0 to 1000", max = 1000) List<Receiver> recipients,
    @Uuid(message = "[Request Body] {templateId} must be UUID") String templateId,
    @Uuid(message = "[Request Body] {recordId} must be UUID") String recordId,
    @DateTime(message = "[Request Body] {requestClosedAt} must be datetime") String requestClosedAt,
    @DateTime(message = "[Request Body] {submitClosedAt} must be datetime") String submitClosedAt,
    @DateTime(message = "[Request Body] {submitClosedAt} must be datetime") String scheduledAt,
    @Hidden Boolean dryRun) implements BulkSendRequest<EmailSendEventTarget> {

  public record Receiver(
      @NotBlank(message = "[Request Body] {email} must be given")
      String email,
      String name,
      Map<@NotBlank(message = "[Request Body] key of {parameters} must be given") String,
          @NotNull(message = "[Request Body] value of {parameters} must be given") String> parameters) implements BulkSendReceiverRequest {

    public Receiver(String email, String name, Map<String, String> parameters) {
      this.email = email != null ? email.trim() : null;
      this.name = name;
      this.parameters = parameters;
    }

    public SendEventTarget toSendEventTarget(
        UUID productId,
        UUID applicationId,
        UUID recordEntryId,
        String billingKey,
        Long collectorId,
        Long recordSequence,
        ZonedDateTime requestedAt) {
      return EmailSendEventTarget.builder()
          .productId(productId)
          .applicationId(applicationId)
          .recordEntryId(recordEntryId)
          .collectorId(collectorId)
          .recordSequence(recordSequence)
          .email(email)
          .name(name)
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

    return EmailSendEvent.builder()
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
    return EmailScheduleEvent.builder()
        .recordEntryId(recordEntryId)
        .productId(productId)
        .applicationId(applicationId)
        .templateId(templateId)
        .scheduledAt(scheduledAt)
        .build();
  }

  @Override
  public BulkSendRecordResponse toBulkSendRecordResponse(EmailSendEventTarget sendEventTarget) {
    return BulkSendEmailRecordResponse.builder()
        .bulkRecordNumber(BulkSendRecordResponse.buildBulkRecordNumber(sendEventTarget.collectorId(), sendEventTarget.recordSequence()))
        .email(sendEventTarget.email())
        .build();
  }
}
