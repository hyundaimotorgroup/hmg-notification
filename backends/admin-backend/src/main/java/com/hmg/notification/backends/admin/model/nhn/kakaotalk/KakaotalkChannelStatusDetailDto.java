package com.hmg.notification.backends.admin.model.nhn.kakaotalk;

import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkChannelStatus;
import lombok.Builder;

@Builder
public record KakaotalkChannelStatusDetailDto(
    String status,
    String statusName,
    String kakaoStatus,
    String kakaoStatusName,
    String kakaoProfileStatus,
    String kakaoProfileStatusName,
    String profileSpamLevel,
    String profileMessageSpamLevel,
    Boolean dormant,
    Boolean block,
    Boolean initialUserRestriction) implements KakaotalkChannelStatus {

}
