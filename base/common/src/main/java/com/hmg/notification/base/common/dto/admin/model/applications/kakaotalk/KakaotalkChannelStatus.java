package com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk;

public interface KakaotalkChannelStatus {

  String status();

  String statusName();

  String kakaoStatus();

  String kakaoStatusName();

  String kakaoProfileStatus();

  String kakaoProfileStatusName();

  String profileSpamLevel();

  String profileMessageSpamLevel();

  Boolean dormant();

  Boolean block();

  Boolean initialUserRestriction();
}
