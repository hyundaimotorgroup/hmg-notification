package com.hmg.notification.base.domain.whatsapp.record.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.UpdateWhatsAppRecordDeliveryReport;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record UpdateWhatsAppRecordDeliveryReportDto(
    String vendorMessageId,
    WhatsAppRecordStatusType status,
    String vendorDeliveryResultCode,
    String vendorDeliveryResultStatus,
    String vendorDeliveryErrorCode,
    String vendorDeliveryErrorStatus,
    Long totalMessageParts,
    BigDecimal totalMessagePrice,
    String currency,
    String failedReason,
    ZonedDateTime doneAt
) implements UpdateWhatsAppRecordDeliveryReport {

}
