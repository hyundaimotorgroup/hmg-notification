package com.hmg.notification.integration.api.send.model.communication.sms;

import com.hmg.notification.integration.api.send.model.communication.BulkSendRecipientGroupRequest;
import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.event.RecipientGroupSendEvent;
import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import com.hmg.notification.base.domain.send.sms.SmsRecipientGroupSendEvent;
import com.hmg.notification.base.domain.send.sms.SmsScheduleEvent;
import jakarta.validation.constraints.Pattern;
import java.time.ZonedDateTime;
import java.util.UUID;

public record BulkSendSmsRecipientGroupRequest(
      @Uuid(message = "[Request Body] {templateId} must be UUID") String templateId,
      @Uuid(message = "[Request Body] {groupId} must be UUID") String groupId,
      @Pattern(regexp = "^[a-z0-9_-]+$", message = "[Request Body] {billingKey} only allowed lowercase letter, -, _ and numbers") String billingKey,
      @DateTime(message = "[Request Body] {requestClosedAt} must be datetime") String requestClosedAt,
      @DateTime(message = "[Request Body] {submitClosedAt} must be datetime") String submitClosedAt,
      @DateTime(message = "[Request Body] {scheduledAt} must be datetime") String scheduledAt) implements BulkSendRecipientGroupRequest {


    @Override
    public RecipientGroupSendEvent toEvent(UUID productId, UUID applicationId, UUID recordEntryId, ZonedDateTime publishedAt) {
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
      return SmsRecipientGroupSendEvent.builder()
          .productId(productId)
          .applicationId(applicationId)
          .recordEntryId(recordEntryId)
          .templateId(UUID.fromString(templateId))
          .groupId(UUID.fromString(groupId))
          .billingKey(billingKey)
          .publishedAt(publishedAt)
          .requestClosedAt(requestClosedAtDateTime)
          .submitClosedAt(submitClosedAtDateTime)
          .scheduledAt(scheduledAtDateTime)
          .build();
    }

  @Override
  public ScheduleEvent toScheduleEvent(UUID recordEntryId, UUID productId, UUID applicationId, ZonedDateTime scheduledAt) {
    return SmsScheduleEvent.builder()
        .recordEntryId(recordEntryId)
        .productId(productId)
        .applicationId(applicationId)
        .templateId(templateId)
        .scheduledAt(scheduledAt)
        .build();
  }
}