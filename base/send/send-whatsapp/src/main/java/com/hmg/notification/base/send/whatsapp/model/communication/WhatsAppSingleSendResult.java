package com.hmg.notification.base.send.whatsapp.model.communication;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import java.util.UUID;

public record WhatsAppSingleSendResult(
    UUID entryId,
    Long globalUniqueId,
    WhatsAppRecordStatusType status) {

}