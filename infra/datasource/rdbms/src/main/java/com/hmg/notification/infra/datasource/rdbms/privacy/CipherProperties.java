package com.hmg.notification.infra.datasource.rdbms.privacy;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("cipher")
public record CipherProperties(String algorithm,
                               String mode,
                               String padding,
                               String encryptionKey,
                               String initializationVector) {

}
