package com.hmg.notification.base.common.dto.admin;

import java.util.UUID;
import lombok.Builder;

@Builder
public record UserTag(
    UUID productId,
    String region,
    String sector
) {

}
