package com.hmg.notification.integration.api.admin.model.communication.product;

import java.util.List;
import lombok.Builder;

@Builder
public record ProductListResponse(List<ProductResponse> products) {

}
