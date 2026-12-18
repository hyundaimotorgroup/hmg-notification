package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.push.model.record.PushRecordHistoryUpdateResult;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushRecordHistoryUpdateResultDetailDto(
    UUID recordEntryId,
    Boolean updated) implements PushRecordHistoryUpdateResult {

}
