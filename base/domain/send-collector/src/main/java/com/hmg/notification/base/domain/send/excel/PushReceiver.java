package com.hmg.notification.base.domain.send.excel;

import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.utils.UuidUtils;
import com.hmg.notification.base.domain.send.push.PushSendEventTarget;
import io.micrometer.common.util.StringUtils;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

public record PushReceiver(
    String deviceId,
//    String type, // TODO : temporary delete type fields, it need to be more consider about alias bulk send
    Map<String, String> parameters
) implements ExcelReceiver {

  public PushReceiver(Map<String, String> mandatoryFields, Map<String, String> parameterFields) {
    this(mandatoryFields.get("deviceId"), parameterFields);
    validatePushFieldType();
  }

  public void validatePushFieldType() {
    if (StringUtils.isBlank(deviceId) || !UuidUtils.checkUuidType(deviceId)) {
      throw CommonNotificationException.of(ErrorType.PUSH_DEVICE_FORMAT_ERROR);
    }
  }

  @Override
  public SendEventTarget toSendEventTarget(UUID productId, UUID applicationId, UUID recordEntryId,
      String billingKey, Long collectorId, Long recordSequence, ZonedDateTime requestedAt) {
    return PushSendEventTarget.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .collectorId(collectorId)
        .deviceId(deviceId)
        .recordSequence(recordSequence)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }
}
