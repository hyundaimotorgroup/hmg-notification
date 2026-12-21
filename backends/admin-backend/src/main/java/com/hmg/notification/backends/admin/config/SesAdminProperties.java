package com.hmg.notification.backends.admin.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("aws.ses")
public record SesAdminProperties(
    String dkimPublicKey,
    String dkimPrivateKey,
    String dkimSelector) {

}
