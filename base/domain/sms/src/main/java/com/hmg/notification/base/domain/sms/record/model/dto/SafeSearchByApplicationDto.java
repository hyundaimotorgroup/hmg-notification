package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntrySearchType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntryStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchByApplicationDto(
    UUID applicationId,
    ZonedDateTime from,
    ZonedDateTime to,
    SmsRecordEntryStatusType status,
    String searchKeyword,
    SmsRecordEntrySearchType searchField,
    List<SmsType> smsTypes,
    SendType sendType,
    PageRequest pageRequest) {

}
