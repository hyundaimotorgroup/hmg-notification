package com.hmg.notification.base.common.dto.admin.model.applications.whatsapp;

import com.hmg.notification.base.common.dto.admin.model.applications.RegisterApplication;
import java.util.UUID;

public interface RegisterWhatsAppApplication extends RegisterApplication {

  UUID productId();

  String name();

  String description();

  String sender();

}
