package com.hmg.notification.base.common.dto.admin;

import com.hmg.notification.base.common.dto.admin.enumerate.ComponentType;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("hmg-notification")
public record HmgNotificationProperties(
    PhaseType phase,
    ComponentType componentType) {

}
