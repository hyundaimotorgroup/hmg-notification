package com.hmg.notification.integration.api.push.model.dto;

import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.APNS_BADGE_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.APNS_BODY_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.APNS_APP_LINK_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.APNS_SOUND_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.APNS_TITLE_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.GCM_BADGE_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.GCM_BODY_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.GCM_APP_LINK_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.GCM_DATA_APP_LINK_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.GCM_DATA_BODY_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.GCM_DATA_TITLE_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.GCM_SOUND_KEY;
import static com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload.GCM_TITLE_KEY;
import static com.hmg.notification.base.common.utils.JsonObjectUtils.putIfAbsent;

import com.hmg.notification.base.common.dto.push.model.template.PushPayloadWithCommon;
import java.util.Objects;
import java.util.Optional;
import lombok.Builder;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

@Builder
public record PushPayloadDto(
    String apnsPayload,
    String gcmPayload,
    String defaultPayload,
    PushCommonPayloadDto commonPayload
) implements PushPayloadWithCommon {

  @Override
  public JSONObject toApns() {
    final var json = StringUtils.isNotBlank(apnsPayload) ?
                     new JSONObject(apnsPayload) :
                     new JSONObject();
    if (commonPayload == null) {
      return json;
    }
    putIfAbsent(
        Objects.isNull(commonPayload.title()),
        json,
        APNS_TITLE_KEY,
        (jsonObject, key) -> jsonObject.put(key, commonPayload.title()));
    putIfAbsent(
        Objects.isNull(commonPayload.body()),
        json,
        APNS_BODY_KEY,
        (jsonObject, key) -> jsonObject.put(key, commonPayload.body()));
    putIfAbsent(
        Objects.isNull(commonPayload.badge()),
        json,
        APNS_BADGE_KEY,
        (jsonObject, key) -> jsonObject.put(
            key,
            Optional.ofNullable(commonPayload.badge()).map(Integer::parseInt).orElse(null)));
    putIfAbsent(
        Objects.isNull(commonPayload.sound()),
        json,
        APNS_SOUND_KEY,
        (jsonObject, key) -> jsonObject.put(key, commonPayload.sound()));
    putIfAbsent(
        Objects.isNull(commonPayload.appLink()),
        json,
        APNS_APP_LINK_KEY,
        (jsonObject, key) -> jsonObject.put(key, commonPayload.appLink())
    );

    return json;
  }

  @Override
  public JSONObject toGcm() {
    return toGcm(true);
  }

  @Override
  public JSONObject toGcm(final Boolean useGcmSystemFieldsForCommon) {
    final var json = StringUtils.isNotBlank(gcmPayload) ?
                     new JSONObject(gcmPayload) :
                     new JSONObject();
    if (commonPayload == null) {
      return json;
    }
    if (useGcmSystemFieldsForCommon) {
      putIfAbsent(
          Objects.isNull(commonPayload.title()),
          json,
          GCM_TITLE_KEY,
          (jsonObject, key) -> jsonObject.put(key, commonPayload.title()));
      putIfAbsent(
          Objects.isNull(commonPayload.body()),
          json,
          GCM_BODY_KEY,
          (jsonObject, key) -> jsonObject.put(key, commonPayload.body()));
      putIfAbsent(
          Objects.isNull(commonPayload.badge()),
          json,
          GCM_BADGE_KEY,
          (jsonObject, key) -> jsonObject.put(key, commonPayload.badge()));
      putIfAbsent(
          Objects.isNull(commonPayload.sound()),
          json,
          GCM_SOUND_KEY,
          (jsonObject, key) -> jsonObject.put(key, commonPayload.sound()));
      putIfAbsent(
          Objects.isNull(commonPayload.appLink()),
          json,
          GCM_APP_LINK_KEY,
          (jsonObject, key) -> jsonObject.put(key, commonPayload.appLink()));
    }
    putIfAbsent(
        Objects.isNull(commonPayload.title()),
        json,
        GCM_DATA_TITLE_KEY,
        (jsonObject, key) -> jsonObject.put(key, commonPayload.title()));
    putIfAbsent(
        Objects.isNull(commonPayload.body()),
        json,
        GCM_DATA_BODY_KEY,
        (jsonObject, key) -> jsonObject.put(key, commonPayload.body()));
    putIfAbsent(
        Objects.isNull(commonPayload.appLink()),
        json,
        GCM_DATA_APP_LINK_KEY,
        (jsonObject, key) -> jsonObject.put(key, commonPayload.appLink()));

    return json;
  }

  @Override
  public String toDefault() {
    return StringUtils.isBlank(defaultPayload) ? commonPayload.body() : defaultPayload;
  }

}
