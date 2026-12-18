package com.hmg.notification.backends.admin.model.product.dto;

import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyListResult;
import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyResult;
import java.util.List;
import lombok.Builder;

@Builder
public record ApiKeyListResultDto(List<? extends ApiKeyResult> apiKeys)
    implements ApiKeyListResult {

}
