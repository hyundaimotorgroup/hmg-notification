package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntrySearchType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntryStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchByApplicationDto(
    UUID applicationId,
    ZonedDateTime from,
    ZonedDateTime to,
    EmailRecordEntryStatusType status,
    String searchKeyword,
    EmailRecordEntrySearchType searchField,
    SendType sendType,
    PageRequest pageRequest
) {

}
