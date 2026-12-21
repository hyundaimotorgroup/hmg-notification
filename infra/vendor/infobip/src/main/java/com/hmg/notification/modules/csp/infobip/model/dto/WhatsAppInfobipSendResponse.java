package com.hmg.notification.modules.csp.infobip.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppVendorSendResponse;
import com.hmg.notification.modules.csp.infobip.model.enumerate.InfobipStatusCode;
import com.infobip.model.WhatsAppSingleMessageInfo;

public record WhatsAppInfobipSendResponse(
    String bulkId,
    String vendorMessageId,
    Integer messageCount,
    WhatsAppRecordStatusType status,
    String vendorResultCode,
    String vendorResultStatus,
    String description) implements WhatsAppVendorSendResponse {

  public static WhatsAppInfobipSendResponse of(
      final String bulkId,
      final WhatsAppSingleMessageInfo messageInfo) {
    final var messageStatus = messageInfo.getStatus();
    final var statusCode = InfobipStatusCode.of(
        messageStatus.getGroupId(),
        messageStatus.getId());
    return new WhatsAppInfobipSendResponse(
        bulkId,
        messageInfo.getMessageId(),
        messageInfo.getMessageCount(),
        statusCode.getWhatsAppStatus(),
        statusCode.getStatusId(),
        statusCode.name(),
        statusCode.getDescription());
  }

}
