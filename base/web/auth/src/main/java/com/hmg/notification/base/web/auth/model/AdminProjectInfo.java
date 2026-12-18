package com.hmg.notification.base.web.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record AdminProjectInfo(
    String projectCode,
    String secretKey,
    String decryptKey,
    String productId
) {

}
