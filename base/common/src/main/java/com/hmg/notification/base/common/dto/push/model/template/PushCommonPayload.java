package com.hmg.notification.base.common.dto.push.model.template;

public interface PushCommonPayload {

  static final String[] APNS_TITLE_KEY = new String[]{"aps", "alert", "title"};
  static final String[] APNS_BODY_KEY = new String[]{"aps", "alert", "body"};
  static final String[] APNS_BADGE_KEY = new String[]{"aps", "badge"};
  static final String[] APNS_SOUND_KEY = new String[]{"aps", "sound"};
  static final String[] APNS_APP_LINK_KEY = new String[]{"data", "appLink"};

  static final String[] GCM_TITLE_KEY = new String[]{"notification", "title"};
  static final String[] GCM_DATA_TITLE_KEY = new String[]{"data", "message", "notification", "title"};
  static final String[] GCM_BODY_KEY = new String[]{"notification", "body"};
  static final String[] GCM_DATA_BODY_KEY = new String[]{"data", "message", "notification", "body"};
  static final String[] GCM_BADGE_KEY = new String[]{"android", "notification", "notification_count"};
  static final String[] GCM_SOUND_KEY = new String[]{"notification", "sound"};
  static final String[] GCM_APP_LINK_KEY = new String[]{"data", "appLink"};
  static final String[] GCM_DATA_APP_LINK_KEY = new String[]{"data", "message", "data", "appLink"};

  String title();

  String body();

  String badge();

  String sound();

  String appLink();

}
