package com.hmg.notification.integration.api.admin.model.dto;

import com.hmg.notification.base.common.dto.admin.model.product.UpdateProduct;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateProductMetaDto(UUID productId, String name, String description, String corpNo, String gmdmCode)
    implements UpdateProduct {

}
