package com.hmg.notification.backends.admin.model.product.dto;

import com.hmg.notification.base.common.dto.admin.model.product.ProductListResult;
import com.hmg.notification.base.common.dto.admin.model.product.ProductResult;
import java.util.List;
import lombok.Builder;

@Builder
public record ProductListResultDto(List<? extends ProductResult> products)
    implements ProductListResult {

}
