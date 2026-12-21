package com.hmg.notification.base.common.dto.admin.model.applications.whatsapp;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import java.util.UUID;

public interface WhatsAppApplication {

  UUID productId();

  UUID applicationId();

  ApplicationRegion applicationRegion();

  String name();

  String description();

  Long businessAccountId();

  String sender();

}
