package com.hmg.notification.infra.datasource.rdbms;


import com.hmg.notification.infra.datasource.rdbms.privacy.CipherProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(CipherProperties.class)
public class SecureEntityConfig {

}
