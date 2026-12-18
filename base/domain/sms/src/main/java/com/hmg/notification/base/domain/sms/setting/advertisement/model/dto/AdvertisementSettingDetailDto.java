package com.hmg.notification.base.domain.sms.setting.advertisement.model.dto;

import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementSettingResult;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record AdvertisementSettingDetailDto(
    Long advertisementSettingId,
    UUID productId,
    String countryCode,
    Boolean sendAdvertisement,
    Boolean sendAfterNight,
    List<SmsAdvertisementOptOutSettingDetailDto> optOutSettings,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements SmsAdvertisementSettingResult {

}
