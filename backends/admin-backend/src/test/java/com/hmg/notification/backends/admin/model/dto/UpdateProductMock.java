package com.hmg.notification.backends.admin.model.dto;

import com.hmg.notification.base.common.dto.admin.model.product.UpdateProduct;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateProductMock(UUID productId, String name, String description, String corpNo, String gmdmCode)
    implements UpdateProduct {

}
