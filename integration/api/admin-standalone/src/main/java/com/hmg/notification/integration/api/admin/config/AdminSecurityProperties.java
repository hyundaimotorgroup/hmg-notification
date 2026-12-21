package com.hmg.notification.integration.api.admin.config;

import java.util.UUID;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("hmg-admin.security")
public record AdminSecurityProperties(UUID adminProductId) {

}