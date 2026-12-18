package com.hmg.notification.base.send.rcs.model.communication;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import java.util.UUID;

public record RcsSingleSendResult(
    UUID entryId,
    Long globalUniqueId,
    RcsRecordStatusType status) {

}