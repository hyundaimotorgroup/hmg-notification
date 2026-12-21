package com.hmg.notification.integration.api.admin.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.model.product.RegisterProduct;
import lombok.Builder;

@Builder
public record RegisterProductDto(String name, String description, PhaseType phase, String corpNo, String gmdmCode)
    implements RegisterProduct {

}
