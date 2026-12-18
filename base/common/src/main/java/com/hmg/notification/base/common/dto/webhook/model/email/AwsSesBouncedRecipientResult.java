package com.hmg.notification.base.common.dto.webhook.model.email;

public interface AwsSesBouncedRecipientResult {

  String status();

  String action();

  String diagnosticCode();

  String emailAddress();
}
