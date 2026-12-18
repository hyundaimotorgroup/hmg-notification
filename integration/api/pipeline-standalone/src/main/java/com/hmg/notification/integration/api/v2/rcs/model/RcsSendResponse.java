package com.hmg.notification.integration.api.v2.rcs.model;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RcsSendResponse(
    UUID recordEntryId,
    Long recordNumber,
    UUID templateId,
    String recipientNumber,
    RcsRecordStatusType status
) {

}
