package com.hmg.notification.backends.email;

import static com.hmg.notification.base.common.utils.MockMethodUtils.extractMockReturnValueHeader;
import static com.hmg.notification.base.common.utils.MockMethodUtils.extractMockServerCallHeader;

import com.hmg.notification.backends.email.model.vo.SendEmailWithContentsAndAttachmentsRequest;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsSesClientFactory;
import java.net.URI;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.EmailContent;
import software.amazon.awssdk.services.sesv2.model.RawMessage;
import software.amazon.awssdk.services.sesv2.model.SesV2Exception;


@Slf4j
@Primary
@Profile("mock")
@Component
class MockAwsEmailClient extends AwsEmailClient {

  private final String mockSendSmsResponse;
  private final SesV2Client mockSesV2Client;

  MockAwsEmailClient(
      @NonNull final AwsSesClientFactory sesClientFactory,
      @Value("${mock.aws.ses.domain}") String domain,
      @Value("${mock.aws.ses.scheme}") String scheme,
      @Value("${mock.aws.ses.region}") Region region,
      @Value("${mock.aws.ses.secret-access-key}") String secretAccessKey,
      @Value("${mock.aws.ses.access-key-id}") String accessKeyId) {
    super(sesClientFactory);
    this.mockSesV2Client = SesV2Client.builder()
        .region(region)
        .credentialsProvider(StaticCredentialsProvider.create(
            AwsBasicCredentials.create(accessKeyId, secretAccessKey))
        )
        .endpointOverride(URI.create(scheme + "://" + domain))
        .build();
    this.mockSendSmsResponse = "mock-message-id";
  }

  @Override
  public String sendSingle(SendEmailWithContentsAndAttachmentsRequest sendSingleEmail) {
    int mockReturnValueDelayMs = extractMockReturnValueHeader();
    if (mockReturnValueDelayMs != -1) {
      try {
        Thread.sleep(mockReturnValueDelayMs);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
      }
      return mockSendSmsResponse;
    }
    String mockServerCallHeader = extractMockServerCallHeader();
    if (mockServerCallHeader != null) {
      var data = generateMimeMessage(sendSingleEmail);
      var rawMessage = RawMessage.builder().data(data).build();
      var content = EmailContent.builder().raw(rawMessage).build();
      var request = software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder().content(content).build();

      try {
        var response = mockSesV2Client.sendEmail(request);

        return response.messageId();
      } catch (SesV2Exception e) {
        log.debug("Send email via AWS SES failed; sendSingleEmail: {}", sendSingleEmail, e);
        throw AwsException.of(
            "Failed to send email; " + sendSingleEmail, ErrorType.AWS_SES_CLIENT_ERROR, e);
      }
    }
    return super.sendSingle(sendSingleEmail);
  }

  @Override
  public String sendSingle(SendEmailWithContentsAndAttachmentsRequest sendSingleEmail, Boolean dryRun) {
    if (Boolean.TRUE.equals(dryRun)) {
      var data = generateMimeMessage(sendSingleEmail);
      var rawMessage = RawMessage.builder().data(data).build();
      var content = EmailContent.builder().raw(rawMessage).build();
      var request = software.amazon.awssdk.services.sesv2.model.SendEmailRequest.builder().content(content).build();

      try {
        var response = mockSesV2Client.sendEmail(request);

        return response.messageId();
      } catch (SesV2Exception e) {
        log.debug("Send email via AWS SES failed; sendSingleEmail: {}", sendSingleEmail, e);
        throw AwsException.of(
            "Failed to send email; " + sendSingleEmail, ErrorType.AWS_SES_CLIENT_ERROR, e);
      }
    }
    return super.sendSingle(sendSingleEmail, dryRun);
  }
}
