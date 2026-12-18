package com.hmg.notification.base.domain.admin.product.model.dto;

import lombok.Builder;

@Builder
public record UpdateProductMetaDto(String name, String description, String corpNo, String gmdmCode) {

}
