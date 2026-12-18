package com.hmg.notification.backends.admin.model.application.kakaotalk;

import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.UpdateKakaotalkApplicationChannelMeta;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateKakaotalkApplicationChannelMetaDto(
    UUID applicationId,
    String channelId,
    String adminPhoneNumber,
    String categoryCode)
    implements UpdateKakaotalkApplicationChannelMeta {

}
