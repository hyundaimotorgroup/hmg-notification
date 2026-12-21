package com.hmg.notification.integration.api.sms.model.communication.setting.advertisement;

import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record AdvertisementSettingResponse(
    Long settingId,
    String countryCode,
    Boolean sendAdvertisement,
    Boolean sendAfterNight,
    List<AdvertisementOptOutSettingResponse> optOutSettings,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
