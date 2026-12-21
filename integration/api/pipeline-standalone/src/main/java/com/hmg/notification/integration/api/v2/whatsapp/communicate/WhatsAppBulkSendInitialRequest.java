package com.hmg.notification.integration.api.v2.whatsapp.communicate;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.ZonedDateTime;
import java.util.List;

public record WhatsAppBulkSendInitialRequest(
    @Uuid(message = "[Request Body] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") String templateId,
    @Enum(message = "[Request Body] {language} must be one of enumerated value", clazz = WhatsAppTemplateLanguage.class) String language,
    String trackingKey,
    @DateTime(message = "[Request Body] {requestClosedAt} must be datetime") String requestClosedAt,
    @DateTime(message = "[Request Body] {submitClosedAt} must be datetime") String submitClosedAt,
    @Hidden // TODO: Remove @Hidden after implementing the scheduled sending
    @DateTime(message = "[Request Body] {scheduledAt} must be datetime") String scheduledAt,
    @Valid @Size(message = "[Request Body] number of {recipients} must be between 0 recipientNumber 1000", max = 1000) List<WhatsAppSendRequest> recipients,
    @Hidden Boolean dryRun) {

  public record BulkSendSchedule(
      ZonedDateTime scheduledAt,
      ZonedDateTime requestClosedAt,
      ZonedDateTime submitClosedAt) {

  }

  public BulkSendSchedule toSchedule() {
    if (scheduledAt != null) {
      final var scheduledAtDateTime = ZonedDateTime.parse(scheduledAt).withSecond(0).withNano(0);
      final var resolvedRequestClosedAt = requestClosedAt != null ? ZonedDateTime.parse(requestClosedAt) : scheduledAtDateTime;
      final var resolvedSubmitClosedAt = submitClosedAt != null ? ZonedDateTime.parse(submitClosedAt) : scheduledAtDateTime.plusDays(1);

      validateClosedAtAfterSubmitClosedAt(resolvedRequestClosedAt, resolvedSubmitClosedAt);
      validateSubmitClosedAtAfterScheduledAt(resolvedSubmitClosedAt, scheduledAtDateTime);

      return new BulkSendSchedule(scheduledAtDateTime, resolvedRequestClosedAt, resolvedSubmitClosedAt);
    } else {
      final var tomorrow = ZonedDateTime.now().plusDays(1);
      final var resolvedRequestClosedAt = requestClosedAt != null ? ZonedDateTime.parse(requestClosedAt) : tomorrow;
      final var resolvedSubmitClosedAt = submitClosedAt != null ? ZonedDateTime.parse(submitClosedAt) : tomorrow;

      validateClosedAtAfterSubmitClosedAt(resolvedRequestClosedAt, resolvedSubmitClosedAt);

      return new BulkSendSchedule(null, resolvedRequestClosedAt, resolvedSubmitClosedAt);
    }
  }

  private static void validateClosedAtAfterSubmitClosedAt(final ZonedDateTime requestClosedAt, final ZonedDateTime submitClosedAt) {
    if (requestClosedAt.isAfter(submitClosedAt)) {
      throw BulkSendException.of(ErrorType.BULK_SEND_REQUEST_CLOSED_AT_ERROR.getMessage(), ErrorType.BULK_SEND_REQUEST_CLOSED_AT_ERROR);
    }
  }

  private static void validateSubmitClosedAtAfterScheduledAt(final ZonedDateTime submitClosedAt, final ZonedDateTime scheduledAt) {
    if (scheduledAt.isBefore(ZonedDateTime.now())) {
      throw BulkSendException.of(ErrorType.BULK_SEND_SCHEDULE_TIME_ERROR.getMessage(), ErrorType.BULK_SEND_SCHEDULE_TIME_ERROR);
    }
    if (!submitClosedAt.isAfter(scheduledAt)) {
      throw BulkSendException.of(ErrorType.BULK_SEND_SUBMIT_CLOSED_AT_ERROR.getMessage(), ErrorType.BULK_SEND_SUBMIT_CLOSED_AT_ERROR);
    }
  }
}
