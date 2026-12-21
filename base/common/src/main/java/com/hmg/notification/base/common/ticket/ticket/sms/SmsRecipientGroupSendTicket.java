package com.hmg.notification.base.common.ticket.ticket.sms;

import com.hmg.notification.base.common.ticket.ticket.RecipientGroupSendTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record SmsRecipientGroupSendTicket(
    UUID recordEntryId,
    UUID productId,
    UUID applicationId,
    UUID templateId,
    UUID groupId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    String billingKey,
    @With Long retryCount) implements RecipientGroupSendTicket {

  private static final RecipientGroupSendTicketTopic TOPIC = RecipientGroupSendTicketTopic.SMS_RECIPIENT_GROUP_SEND;

  @Override
  public String getTopic(final DlqStepType step) {
    return TOPIC.getTopic(step);
  }

  public SmsRecipientGroupSendTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }
}
