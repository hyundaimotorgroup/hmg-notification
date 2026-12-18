package com.hmg.notification.base.send.rcs.model.communication;

import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplicationResult;
import java.util.UUID;

public record RcsSendContext(
    RcsApplicationResult application,
    UUID templateId,
    String trackingKey) {

  public static RcsSendContext of(
      final RcsApplicationResult application,
      final UUID templateId,
      final String trackingKey) {
    return new RcsSendContext(application, templateId, trackingKey);
  }
}