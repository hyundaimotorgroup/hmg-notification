package com.hmg.notification.backends.admin.model.nhn.kakaotalk;

public record SenderProfileResponse(
    String plusFriendId,
    String senderKey,
    String categoryCode,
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

  public KakaotalkChannelStatusDetailDto toDetailDto() {
    return KakaotalkChannelStatusDetailDto.builder()
        .status(status)
        .statusName(statusName)
        .kakaoStatus(kakaoStatus)
        .kakaoStatusName(kakaoStatusName)
        .kakaoProfileStatus(kakaoProfileStatus)
        .kakaoProfileStatusName(kakaoProfileStatusName)
        .profileSpamLevel(profileSpamLevel)
        .profileMessageSpamLevel(profileMessageSpamLevel)
        .dormant(dormant)
        .block(block)
        .initialUserRestriction(initialUserRestriction)
        .build();
  }

}
