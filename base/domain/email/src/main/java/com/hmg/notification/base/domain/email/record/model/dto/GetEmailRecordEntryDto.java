package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record GetEmailRecordEntryDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType  sendType
) {

}
