package com.hmg.notification.base.common.dto.sms.model.template;

import java.time.ZonedDateTime;
import java.util.UUID;

public interface SmsPayloadAttachment {

  UUID productId();

  UUID entryId();

  UUID templateId();

  Integer payloadId();

  Integer attachmentId();

  String filename();

  String location();

  Long size();

  String cspAttachmentId();

  ZonedDateTime cspAttachedAt();

}
