package com.hmg.notification.modules.csp.aws;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("aws")
public record AwsProperties(
    String region,
    String accessKeyId,
    String secretAccessKey,
    String s3Bucket,
    Ses ses,
    String configSecretName,
    Boolean useSystemDefault) {

  public record Ses(
      @DefaultValue(value = "true")
      Boolean retryEnabled
  ) {

  }
}
