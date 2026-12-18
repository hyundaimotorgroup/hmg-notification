package com.hmg.notification.integration.api.send.model.communication.email;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.ticket.event.ResendEvent;
import com.hmg.notification.base.domain.send.email.EmailResendEvent;
import com.hmg.notification.integration.api.send.model.communication.BulkResendRequest;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.apache.commons.lang3.BooleanUtils;

public record BulkResendEmailRequest(
    @Hidden Boolean includeUndeliveredRecipients,
    @NotNull(message = "[Request Body] {recordId} must be given") @Uuid(message = "[Request Body] {recordId} must be UUID") String recordId,
    @DateTime(message = "[Request Body] {submitClosedAt} must be datetime") String submitClosedAt,
    @Hidden Boolean dryRun
) implements BulkResendRequest {

  @Override
  public ResendEvent toResendEvent(
      final UUID productId,
      final UUID applicationId,
      final ZonedDateTime publishedAt) {
    final var tomorrow = ZonedDateTime.now().plusDays(1);
    return EmailResendEvent.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(UUID.fromString(recordId))
        .publishedAt(publishedAt)
        .submitClosedAt(submitClosedAt != null ? ZonedDateTime.parse(submitClosedAt) : tomorrow)
        .requestClosedAt(ZonedDateTime.now())
        .includeUndeliveredRecipients(BooleanUtils.isTrue(includeUndeliveredRecipients))
        .build();
  }
}
