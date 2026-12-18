package com.hmg.notification.modules.csp.aws;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public record ExternalAwsPayerCredential(
    String region,
    String accessKey,
    String secretKey
) {

}
