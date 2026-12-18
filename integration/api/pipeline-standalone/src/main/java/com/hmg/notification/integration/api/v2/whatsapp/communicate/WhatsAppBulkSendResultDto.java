package com.hmg.notification.integration.api.v2.whatsapp.communicate;

import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppBulkSendResult;
import java.util.Collection;
import java.util.UUID;

public record WhatsAppBulkSendResultDto(
    UUID entryId,
    UUID templateId,
    Collection<WhatsAppSendResultDto> tickets
) implements WhatsAppBulkSendResult {

}