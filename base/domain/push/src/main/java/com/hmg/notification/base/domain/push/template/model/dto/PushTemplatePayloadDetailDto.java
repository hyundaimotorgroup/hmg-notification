package com.hmg.notification.base.domain.push.template.model.dto;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.dto.push.model.template.PushPayloadTransformer;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayloadResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import org.json.JSONObject;

@Builder
public record PushTemplatePayloadDetailDto(
    UUID entryId,
    UUID productId,
    UUID templateId,
    Integer payloadId,
    String locale,
    String apnsPayload,
    String gcmPayload,
    String defaultPayload,
    ZonedDateTime createdAt,
    String createdBy)
    implements PushTemplatePayloadResult, Creatable, PushPayloadTransformer {

  @Override
  public JSONObject toApns() {
    return new JSONObject(apnsPayload);
  }

  @Override
  public JSONObject toGcm() {
    return new JSONObject(gcmPayload);
  }

  @Override
  public String toDefault() {
    return defaultPayload;
  }

}
