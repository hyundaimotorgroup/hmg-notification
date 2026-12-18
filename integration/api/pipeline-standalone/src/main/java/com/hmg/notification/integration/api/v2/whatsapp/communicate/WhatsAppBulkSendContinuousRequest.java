package com.hmg.notification.integration.api.v2.whatsapp.communicate;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;

public record WhatsAppBulkSendContinuousRequest(
    @Uuid(message = "[Request Body] {recordEntryId} must be given") String recordEntryId,
    @Valid @Size(message = "[Request Body] number of {recipients} must be between 0 recipientNumber 1000", max = 1000) List<WhatsAppSendRequest> recipients) {

}
