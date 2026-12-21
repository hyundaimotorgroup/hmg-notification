package com.hmg.notification.base.common.dto.email.model.template;

import java.util.UUID;

public interface EmailPayloadAttachment {

  UUID productId();

  UUID entryId();

  UUID templateId();

  Integer payloadId();

  Integer attachmentId();

  Boolean content();

  String filename();

  String location();

  Long size();
}
