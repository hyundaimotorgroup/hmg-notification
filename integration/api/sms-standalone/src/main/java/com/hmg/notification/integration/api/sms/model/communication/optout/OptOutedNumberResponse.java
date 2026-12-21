package com.hmg.notification.integration.api.sms.model.communication.optout;

import com.hmg.notification.base.common.api.privacy.Masking;
import com.hmg.notification.base.common.api.privacy.MaskingType;
import lombok.Builder;

@Builder
public record OptOutedNumberResponse(
    Long optOutSettingId,
    @Masking(type = MaskingType.PHONE_NUMBER) String number,
    String createdAt
) {

}
