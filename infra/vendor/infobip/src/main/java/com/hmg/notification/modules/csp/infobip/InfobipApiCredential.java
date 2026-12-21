package com.hmg.notification.modules.csp.infobip;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public record InfobipApiCredential(
    String baseUrl,
    String apiKey
) {

}
