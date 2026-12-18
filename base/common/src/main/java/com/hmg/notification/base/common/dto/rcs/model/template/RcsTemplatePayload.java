package com.hmg.notification.base.common.dto.rcs.model.template;

import java.util.UUID;

public interface RcsTemplatePayload {

  Long id();

  UUID entryId();

  UUID productId();

  UUID applicationId();

  String name();

  String label();

  RcsContent content();

  String description();

}
