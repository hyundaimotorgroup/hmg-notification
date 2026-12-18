package com.hmg.notification.base.domain.rcs.setting.webhook.model.dto;

import com.hmg.notification.base.common.dto.rcs.model.record.crud.UpdateRcsRecordSeen;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record UpdateRcsRecordSeenDto(
    String vendorMessageId,
    ZonedDateTime seenAt
) implements UpdateRcsRecordSeen {

}
