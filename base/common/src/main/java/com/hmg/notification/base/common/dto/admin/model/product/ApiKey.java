package com.hmg.notification.base.common.dto.admin.model.product;

import java.util.UUID;

public interface ApiKey {

  UUID productId();

  UUID applicationId();

  UUID apiKey();

  Boolean enabled();
}
