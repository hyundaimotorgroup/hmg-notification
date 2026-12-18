package com.hmg.notification.base.common.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntrySearchType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntryStatusType;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record EmailRecordEntrySearchOption(
    ZonedDateTime from,
    ZonedDateTime to,
    EmailRecordEntryStatusType status,
    String searchKeyword,
    EmailRecordEntrySearchType searchField,
    SendType sendType,
    int page,
    int size
) {
  
}
