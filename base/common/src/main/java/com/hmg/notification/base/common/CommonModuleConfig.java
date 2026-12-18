package com.hmg.notification.base.common;

import com.hmg.notification.base.common.dto.admin.HmgAdminAuthProperties;
import com.hmg.notification.base.common.dto.admin.HmgNotificationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({HmgNotificationProperties.class, HmgAdminAuthProperties.class})
public class CommonModuleConfig {

}
