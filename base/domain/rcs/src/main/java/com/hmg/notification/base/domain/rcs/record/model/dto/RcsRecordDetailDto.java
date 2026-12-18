package com.hmg.notification.base.domain.rcs.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RcsRecordDetailDto(
    Long recordId,
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long globalUniqueId,
    UUID templateId,
    String templateName,
    Long payloadId,
    RcsMessageMode messageMode,
    String sender,
    String trackingKey,
    String idempotencyKey,
    SendType sendType,
    String recipientNumber,
    Integer countryCode,
    RcsRecordStatusType status,
    RcsVendorTarget vendorTarget,
    String vendorRequestId,
    String vendorMessageId,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    ZonedDateTime seenAt,
    String vendorSendResultCode,
    String vendorSendResultStatus,
    String vendorDeliveryResultCode,
    String vendorDeliveryResultStatus,
    String vendorDeliveryErrorCode,
    String vendorDeliveryErrorStatus,
    Long totalMessageParts,
    BigDecimal totalMessagePrice,
    String currency,
    String trafficType,
    String failedReason,
    Boolean ableToResend,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements RcsRecordResult {
  private static final UUID mockUUID = UUID.fromString("11111111-1111-1111-1111-111111111111");

  public static RcsRecordResult sampleForWebhookValidation(UUID productId) {
    var now = ZonedDateTime.now();
    return RcsRecordDetailDto.builder()
        .recordId(1L)
        .productId(productId)
        .applicationId(mockUUID)
        .entryId(mockUUID)
        .globalUniqueId(1L)
        .templateId(mockUUID)
        .templateName("templateName")
        .payloadId(1L)
        .messageMode(RcsMessageMode.TEMPLATE)
        .sender("SENDER_TEST")
        .trackingKey("trackingKey")
        .idempotencyKey("idempotencyKey")
        .sendType(SendType.SINGLE)
        .recipientNumber("+821012341234")
        .countryCode(82)
        .status(RcsRecordStatusType.REQUEST_SUBMITTED)
        .vendorTarget(RcsVendorTarget.INFOBIP)
        .vendorRequestId("177571630451604318321648")
        .vendorMessageId("177571630451604318321648")
        .requestedAt(now)
        .submittedAt(now)
        .deliveredAt(now)
        .failedAt(null)
        .seenAt(now)
        .vendorSendResultCode("1:26")
        .vendorSendResultStatus("PENDING_ACCEPTED")
        .vendorDeliveryResultCode("3:5")
        .vendorDeliveryResultCode("DELIVERED_TO_HANDSET")
        .vendorDeliveryErrorCode("0:0")
        .vendorDeliveryErrorStatus("NO_ERROR")
        .totalMessageParts(1L)
        .totalMessagePrice(BigDecimal.valueOf(0.005))
        .currency("EUR")
        .trafficType(null)
        .failedReason(null)
        .ableToResend(false)
        .createdAt(now)
        .createdBy("UNKNOWN")
        .updatedAt(now)
        .updatedBy("UNKNOWN")
        .build();
  }

}