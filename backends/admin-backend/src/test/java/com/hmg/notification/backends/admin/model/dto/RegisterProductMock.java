package com.hmg.notification.backends.admin.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.model.product.RegisterProduct;
import lombok.Builder;

@Builder
public record RegisterProductMock(String name, String description, PhaseType phase, String corpNo, String gmdmCode)
    implements RegisterProduct {

}
