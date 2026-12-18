package com.hmg.notification.integration.api.sms.model.communication.record;

import com.hmg.notification.base.common.api.response.SingleResponse;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record RecordResponse(
    String recordId,
    Integer recordNumber,
    String senderNumber,
    String recipientNumber,
    String optOutNumber,
    String deliveryType,
    String type,
    String title,
    String body,
    String status,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String resultCode,
    String failedReason) implements SingleResponse<RecordResponse> {

  @Override
  public RecordResponse item() {
    return this;
  }

}
