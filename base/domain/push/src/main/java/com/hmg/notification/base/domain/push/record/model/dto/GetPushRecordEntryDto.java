package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record GetPushRecordEntryDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType
) {

}
