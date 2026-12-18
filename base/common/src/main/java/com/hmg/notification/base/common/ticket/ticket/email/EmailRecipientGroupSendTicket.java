package com.hmg.notification.base.common.ticket.ticket.email;

import com.hmg.notification.base.common.ticket.ticket.RecipientGroupSendTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record EmailRecipientGroupSendTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    UUID groupId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    @With Long retryCount
) implements RecipientGroupSendTicket {

  private static final RecipientGroupSendTicketTopic TOPIC = RecipientGroupSendTicketTopic.EMAIL_RECIPIENT_GROUP_SEND;

  @Override
  public String getTopic(DlqStepType step) {
    return TOPIC.getTopic(step);
  }

  public EmailRecipientGroupSendTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }
}
