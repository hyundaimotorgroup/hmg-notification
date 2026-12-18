package com.hmg.notification.base.send.rcs.model.ticket;

import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import java.util.Map;
import lombok.Builder;

@Builder(toBuilder = true)
public record RcsTicketDto(
    Long globalUniqueId,
    Long recordId,
    Integer countryCode,
    String recipientNumber,
    String idempotencyKey,
    Map<String, String> parameters
) {

  public static RcsTicketDto initialize(
      RcsRecordResult recordResult,
      Map<String, String> parameters) {
    return RcsTicketDto.builder()
        .recordId(recordResult.recordId())
        .globalUniqueId(recordResult.globalUniqueId())
        .countryCode(recordResult.countryCode())
        .recipientNumber(recordResult.recipientNumber())
        .idempotencyKey(recordResult.idempotencyKey())
        .parameters(parameters)
        .build();
  }

}
