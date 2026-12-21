package com.hmg.notification.base.common.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntrySearchType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntryStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record SmsRecordEntrySearchOption(
    ZonedDateTime from,
    ZonedDateTime to,
    SmsRecordEntryStatusType status,
    String searchKeyword,
    SmsRecordEntrySearchType searchField,
    List<SmsType> smsTypes,
    SendType sendType,
    int page,
    int size
) {

}
