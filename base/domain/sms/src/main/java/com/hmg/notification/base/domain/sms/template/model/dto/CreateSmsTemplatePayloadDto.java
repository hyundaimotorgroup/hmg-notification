package com.hmg.notification.base.domain.sms.template.model.dto;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateSmsTemplatePayloadDto(
    UUID productId,
    UUID entryId,
    SmsType type,
    String title,
    String body,
    SmsDeliveryType deliveryType,
    Long advertisementOptOutSettingId) {

}
