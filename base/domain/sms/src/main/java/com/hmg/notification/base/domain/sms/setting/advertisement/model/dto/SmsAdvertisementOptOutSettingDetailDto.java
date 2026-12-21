package com.hmg.notification.base.domain.sms.setting.advertisement.model.dto;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementOptOutSettingResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsAdvertisementOptOutSettingDetailDto(
    Long advertisementOptOutSettingId,
    UUID productId,
    Long advertisementSettingId,
    SmsOptOutType type,
    String number,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements SmsAdvertisementOptOutSettingResult {

}
