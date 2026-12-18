package com.hmg.notification.integration.api.send.model.communication.recipient;

import java.util.Map;

public interface RecipientResponse {

  Map<String, String> parameters();

  Integer rowNumber();
}
