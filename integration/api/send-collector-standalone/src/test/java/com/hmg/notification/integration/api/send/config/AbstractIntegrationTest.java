package com.hmg.notification.integration.api.send.config;

import com.hmg.notification.base.common.dto.admin.HmgAdminAuthProperties;
import com.hmg.notification.base.common.dto.admin.HmgNotificationProperties;
import com.hmg.notification.modules.csp.aws.ExternalAwsCredentialProvider;
import com.hmg.notification.modules.csp.aws.ExternalAwsPayerCredential;
import com.hmg.notification.modules.csp.aws.SecretProperties;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.DockerClientFactory;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sts.StsClient;

public class AbstractIntegrationTest {

  @BeforeAll
  static void checkDockerAvailable() {
    Assumptions.assumeTrue(
        DockerClientFactory.instance().isDockerAvailable(),
        "Docker is not available - skipping integration tests");
  }

  @MockitoBean
  protected StsClient stsClient;

  @MockitoBean
  protected SnsClient snsClient;

  @MockitoBean
  protected SesV2Client sesV2Client;

  @MockitoBean
  protected SecretProperties secretProperties;

  @MockitoBean
  protected HmgNotificationProperties hmgNotificationProperties;

  @MockitoBean
  protected HmgAdminAuthProperties hmgAdminAuthProperties;

  @MockitoBean
  protected ExternalAwsCredentialProvider externalAwsCredentialProvider;

  @MockitoBean
  protected ExternalAwsPayerCredential externalAwsPayerCredential;
}
