package com.hmg.notification.base.domain.sms.template.model.dto;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplatePayloadResult;
import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.SmsAdvertisementOptOutSettingDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsTemplatePayloadDetailDto(
    Integer payloadId,
    UUID entryId,
    UUID productId,
    String title,
    String body,
    SmsType type,
    Boolean archived,
    ZonedDateTime createdAt,
    String createdBy,
    List<SmsPayloadAttachmentDetailDto> attachments,
    SmsDeliveryType deliveryType,
    SmsAdvertisementOptOutSettingDetailDto optOutSetting)
    implements SmsTemplatePayloadResult {

}
