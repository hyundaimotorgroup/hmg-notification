package com.hmg.notification.base.common.dto.admin.service;

import com.hmg.notification.base.common.dto.admin.model.product.FullyQualifiedApiKeyResult;
import com.hmg.notification.base.common.dto.admin.model.product.ProductResult;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public interface AdminServiceInterface {
  FullyQualifiedApiKeyResult getApiKey(@NotNull UUID productId, @NotNull UUID applicationId);

  ProductResult getProductFromId(@NotNull UUID productId);
}
