package com.hmg.notification.base.domain.admin.product.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import lombok.Builder;

@Builder
public record CreateProductDto(String name, String description, PhaseType phase, String corpNo, String gmdmCode) {

}
