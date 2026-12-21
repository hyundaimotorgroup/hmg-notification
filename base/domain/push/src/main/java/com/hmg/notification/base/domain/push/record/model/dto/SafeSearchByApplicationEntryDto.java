package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntrySearchType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntryStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchByApplicationEntryDto(
    UUID applicationId,
    ZonedDateTime from,
    ZonedDateTime to,
    PushRecordEntryStatusType status,
    String searchKeyword,
    PushRecordEntrySearchType searchField,
    SendType sendType,
    PageRequest pageRequest
) {

}
