package com.hmg.notification.integration.api.send.model.communication.sms;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.ticket.event.ResendEvent;
import com.hmg.notification.base.domain.send.sms.SmsResendEvent;
import com.hmg.notification.integration.api.send.model.communication.BulkResendRequest;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.apache.commons.lang3.BooleanUtils;

public record BulkResendSmsRequest(
    @Hidden Boolean includeUndeliveredRecipients,
    @NotNull(message = "[Request Body] {recordId} must be given") @Uuid(message = "[Request Body] {recordId} must be UUID") String recordId,
    @DateTime(message = "[Request Body] {submitClosedAt} must be datetime") String submitClosedAt,
    @Pattern(regexp = "^[a-z0-9_-]+$", message = "[Request Body] {billingKey} only allowed lowercase letter, -, _ and numbers") String billingKey,
    @Hidden Boolean dryRun) implements BulkResendRequest {

  public BulkResendSmsRequest(
      final Boolean includeUndeliveredRecipients,
      final String recordId,
      final String submitClosedAt,
      final String billingKey,
      final Boolean dryRun) {
    this.includeUndeliveredRecipients = BooleanUtils.isTrue(includeUndeliveredRecipients);
    this.submitClosedAt = submitClosedAt;
    this.recordId = recordId;
    this.billingKey = billingKey;
    this.dryRun = BooleanUtils.isTrue(dryRun);
  }

  public ResendEvent toResendEvent(
      final UUID productId,
      final UUID applicationId,
      final ZonedDateTime publishedAt) {
    final var tomorrow = ZonedDateTime.now().plusDays(1);
    return SmsResendEvent.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(UUID.fromString(recordId))
        .publishedAt(publishedAt)
        .billingKey(billingKey)
        .submitClosedAt(submitClosedAt != null ? ZonedDateTime.parse(submitClosedAt) : tomorrow)
        .requestClosedAt(ZonedDateTime.now())
        .includeUndeliveredRecipients(BooleanUtils.isTrue(includeUndeliveredRecipients))
        .build();
  }

}
