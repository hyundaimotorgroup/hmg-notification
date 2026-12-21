package com.hmg.notification.base.send.whatsapp.model.ticket;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppSendParameterDto;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Builder(toBuilder = true)
public record WhatsAppTicketDto(
    Long globalUniqueId,
    Long recordId,
    Integer countryCode,
    String recipientNumber,
    String idempotencyKey,
    WhatsAppRecordStatusType status,
    WhatsAppSendParameterDto parameter
) {

  public static WhatsAppTicketDto initialize(
      WhatsAppRecordResult recordResult,
      WhatsAppSendParameterDto parameter) {
    return WhatsAppTicketDto.builder()
        .recordId(recordResult.recordId())
        .globalUniqueId(recordResult.globalUniqueId())
        .countryCode(recordResult.countryCode())
        .recipientNumber(recordResult.recipientNumber())
        .idempotencyKey(recordResult.idempotencyKey())
        .status(recordResult.status())
        .parameter(parameter)
        .build();
  }
}
