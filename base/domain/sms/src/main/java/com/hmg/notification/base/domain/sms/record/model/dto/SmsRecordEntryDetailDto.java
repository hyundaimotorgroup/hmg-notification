package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordEntryResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsRecordEntryDetailDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType,
    UUID templateId,
    String templateName,
    String type,
    SmsDeliveryType deliveryType,
    String senderNumber,
    String optOutNumber,
    SmsOptOutType optOutType,
    MessageSizeLimitPolicy messageSizeLimitPolicy,
    String resendStatus,
    UUID resentByRecordId,
    ZonedDateTime scheduledAt,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime canceledAt)
    implements SmsRecordEntryResult {

}
