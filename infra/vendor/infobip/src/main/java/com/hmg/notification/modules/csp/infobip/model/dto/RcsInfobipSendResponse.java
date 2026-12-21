package com.hmg.notification.modules.csp.infobip.model.dto;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.modules.csp.infobip.model.enumerate.InfobipStatusCode;
import com.infobip.model.MessageResponseDetails;

public record RcsInfobipSendResponse(
    String bulkId,
    String vendorMessageId,
    RcsRecordStatusType status,
    String vendorResultCode,
    String vendorResultStatus,
    String description) {

  public static RcsInfobipSendResponse of(
      final String bulkId,
      final MessageResponseDetails messageResponseDetails) {
    final var messageStatus = messageResponseDetails.getStatus();
    final var statusCode = InfobipStatusCode.of(
        messageStatus.getGroupId(),
        messageStatus.getId());
    return new RcsInfobipSendResponse(
        bulkId,
        messageResponseDetails.getMessageId(),
        statusCode.getRcsStatus(),
        statusCode.getStatusId(),
        statusCode.name(),
        statusCode.getDescription());
  }

}
