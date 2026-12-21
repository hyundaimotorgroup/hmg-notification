package com.hmg.notification.backends.admin.model.nhn.kakaotalk;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record AuthenticateSenderProfileRequest(
    String plusFriendId,
    String token) {

  public static AuthenticateSenderProfileRequest of(String plusFriendId, String token) {
    return AuthenticateSenderProfileRequest.builder()
        .plusFriendId(plusFriendId)
        .token(token)
        .build();
  }
}
