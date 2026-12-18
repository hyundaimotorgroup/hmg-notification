package com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk;

import lombok.Builder;

@Builder
public record KakaotalkChannelStatusResponse(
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
    Boolean initialUserRestriction) {

}
