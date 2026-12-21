package com.hmg.notification.modules.csp.nhn;

import com.hmg.notification.modules.csp.nhn.interceptor.NhnCloudKeyModifierInterceptor;
import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties({NhnCloudProperties.class})
public class NhnCloudConfig {

  private static final String X_SECRET_KEY = "X-Secret-Key";

  @Bean(name = "nhnCloudSmsTemplate")
  public RestTemplate nhnCloudSmsTemplate(NhnCloudProperties nhnCloudProperties) {
    return new RestTemplateBuilder()
        .interceptors(new NhnCloudKeyModifierInterceptor(nhnCloudProperties.sms().secretKey()))
        .build();
  }

  @Bean(name = "nhnCloudKtbTemplate")
  public RestTemplate nhnCloudKtbTemplate(NhnCloudProperties nhnCloudProperties) {
    return new RestTemplateBuilder()
        .interceptors(new NhnCloudKeyModifierInterceptor(nhnCloudProperties.ktb().secretKey()))
        .readTimeout(Duration.ofSeconds(20))
        .build();
  }

  @Bean(name = "nhnCloudKtbMultipartTemplate")
  public RestTemplate nhnCloudKtbMultipartTemplate(NhnCloudProperties nhnCloudProperties) {
    return new RestTemplateBuilder()
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
        .defaultHeader(X_SECRET_KEY, nhnCloudProperties.ktb().secretKey())
        .readTimeout(Duration.ofSeconds(20))
        .build();
  }
}
