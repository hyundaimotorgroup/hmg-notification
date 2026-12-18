package com.hmg.notification.integration.api.v2.whatsapp.communicate;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppSendResponse(
    UUID recordEntryId,
    Long recordNumber,
    UUID templateId,
    String recipientNumber,
    WhatsAppRecordStatusType status) {

}
