package com.hmg.notification.base.common.dto.admin.model.applications.sms;

public interface SmsSenderNumberStatusResult {

  Boolean use();

  Boolean block();

  String blockReason();
}
