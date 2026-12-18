package com.hmg.notification.base.domain.push.record.model.dto;

import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CountUnreadPushRecordsDto(@NotNull UUID applicationId, @NotNull UUID deviceId,
                                        @NotNull ZonedDateTime from, @NotNull ZonedDateTime to) {

}
