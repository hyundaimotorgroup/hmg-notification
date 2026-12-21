package com.hmg.notification.base.common.dto.admin;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("hmg-admin.auth")
public record HmgAdminAuthProperties(
    String region,
    String webHost
) {

}
