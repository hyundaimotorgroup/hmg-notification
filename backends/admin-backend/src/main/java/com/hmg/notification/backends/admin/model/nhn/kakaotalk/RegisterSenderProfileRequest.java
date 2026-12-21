package com.hmg.notification.backends.admin.model.nhn.kakaotalk;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record RegisterSenderProfileRequest(
    String plusFriendId,
    String phoneNo,
    String categoryCode) {

  public static RegisterSenderProfileRequest of(
      String plusFriendId,
      String phoneNo,
      String categoryCode) {
    return RegisterSenderProfileRequest.builder()
        .plusFriendId(plusFriendId)
        .phoneNo(phoneNo)
        .categoryCode(categoryCode)
        .build();
  }
}
