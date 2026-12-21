package com.hmg.notification.base.domain.rcs.record.dto;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.UpdateRcsRecordDeliveryReport;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record UpdateRcsRecordDeliveryReportDto(
    String vendorMessageId,
    RcsRecordStatusType status,
    String vendorDeliveryResultCode,
    String vendorDeliveryResultStatus,
    String vendorDeliveryErrorCode,
    String vendorDeliveryErrorStatus,
    Long totalMessageParts,
    BigDecimal totalMessagePrice,
    String trafficType,
    String currency,
    String failedReason,
    ZonedDateTime doneAt
) implements UpdateRcsRecordDeliveryReport {

}
