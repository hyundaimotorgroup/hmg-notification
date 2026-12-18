package com.hmg.notification.base.common.dto.email.model.template;

import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import java.util.List;
import java.util.UUID;

public interface EmailTemplatePayload {

  UUID productId();

  UUID entryId();

  Integer payloadId();

  EmailDeliveryType deliveryType();

  String subject();

  String text();

  String html();

  Boolean confirmed();

  Boolean archived();

  String locale();

  List<? extends EmailPayloadAttachment> attachments();

  List<? extends EmailPayloadAttachment> contents();
}
