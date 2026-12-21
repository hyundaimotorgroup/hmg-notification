package com.hmg.notification.base.common.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntrySearchType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntryStatusType;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record PushRecordEntrySearchOption(
    ZonedDateTime from,
    ZonedDateTime to,
    PushRecordEntryStatusType status,
    String searchKeyword,
    PushRecordEntrySearchType searchField,
    SendType sendType,
    int page,
    int size
) {

}
