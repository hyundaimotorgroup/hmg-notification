package com.hmg.notification.infra.datasource.opensearch;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("spring.opensearch")
public record OpenSearchProperties(
    String scheme,
    String domain,
    Integer port,
    String username,
    String password
) {

}
