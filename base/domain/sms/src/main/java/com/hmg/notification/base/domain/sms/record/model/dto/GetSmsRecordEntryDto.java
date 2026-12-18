package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record GetSmsRecordEntryDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType) {

}
