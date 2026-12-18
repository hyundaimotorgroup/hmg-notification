package com.hmg.notification.integration.api.sms.model.communication.setting.advertisement;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record AdvertisementOptOutSettingResponse(
    Long optOutSettingId,
    String number,
    SmsOptOutType type,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
