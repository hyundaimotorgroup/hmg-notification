package com.hmg.notification.backends.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.email.model.vo.SendEmailWithContentsAndAttachmentsRequest;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.AwsSesQuotaExceededException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsSesClientFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.awscore.exception.AwsErrorDetails;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.BadRequestException;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;
import software.amazon.awssdk.services.sesv2.model.SendEmailResponse;
import software.amazon.awssdk.services.sesv2.model.TooManyRequestsException;

public class AwsEmailClientTest {

  private static final String FROM_ARN = "arn:aws:ses:ap-northeast-2:mock:identity/example.com";

  private final SesV2Client sesClient;
  private final AwsSesClientFactory sesClientFactory;
  private final AwsEmailClient awsEmailClient;

  public AwsEmailClientTest() {
    this.sesClient = mock(SesV2Client.class);
    this.sesClientFactory = mock(AwsSesClientFactory.class);
    this.awsEmailClient = new AwsEmailClient(sesClientFactory);
    when(sesClientFactory.getClient(eq(FROM_ARN)))
        .thenReturn(sesClient);
  }

  SendEmailWithContentsAndAttachmentsRequest generateSendEmailContent() {
    return SendEmailWithContentsAndAttachmentsRequest.builder()
        .fromArn(FROM_ARN)
        .fromEmail("test-sender@example.com")
        .fromName("test-sender")
        .toEmail("test-receiver@example.com")
        .toName("test-receiver")
        .subject("test subject")
        .text("test text")
        .html("test html")
        .deliveryType(EmailDeliveryType.GENERAL)
        .build();
  }

  @Test
  @DisplayName("Send single email; Success")
  public void sendSingleTest_Success() {
    // given
    var emailContent = generateSendEmailContent();

    var response = SendEmailResponse.builder()
        .messageId("test-ses-message-id")
        .build();
    when(sesClient.sendEmail(any(SendEmailRequest.class))).thenReturn(response);

    // when
    var actual = awsEmailClient.sendSingle(emailContent);

    // then
    assertThat(actual).isEqualTo("test-ses-message-id");
    verify(sesClient, times(1)).sendEmail(any(SendEmailRequest.class));
  }

  @Test
  @DisplayName("Send single email; maximum sending rate exceeded")
  public void sendSingleTest_Failure_MaximumSendingRateExceeded() {
    // given
    var emailContent = generateSendEmailContent();

    var exception = TooManyRequestsException.builder()
        .awsErrorDetails(
            AwsErrorDetails.builder()
                .errorMessage("Maximum sending rate exceeded.")
                .errorCode("TooManyRequestsException")
                .serviceName("SesV2")
                .build()
        )
        .statusCode(429)
        .build();
    when(sesClient.sendEmail(any(SendEmailRequest.class))).thenThrow(exception);

    // when
    var result = catchThrowableOfType(AwsSesQuotaExceededException.class, () -> awsEmailClient.sendSingle(emailContent));
    assertThat(result.getMessage()).contains("Email sending rate exceeded;");
    assertThat(result.getErrorType()).isEqualTo(ErrorType.AWS_SES_SENDING_RATE_EXCEEDED_ERROR);

    // then
    verify(sesClient, times(1)).sendEmail(any(SendEmailRequest.class));
  }

  @Test
  @DisplayName("Send single email; maximum sending rate exceeded with additional message")
  public void sendSingleTest_Failure_MaximumSendingRateExceeded_AdditionalMessage() {
    // given
    var emailContent = generateSendEmailContent();

    var exception = TooManyRequestsException.builder()
        .awsErrorDetails(
            AwsErrorDetails.builder()
                .errorMessage("Maximum sending rate exceeded. Sending limit reached for pool <sg_637423258212>.")
                .errorCode("TooManyRequestsException")
                .serviceName("SesV2")
                .build()
        )
        .statusCode(429)
        .build();
    when(sesClient.sendEmail(any(SendEmailRequest.class))).thenThrow(exception);

    // when
    var result = catchThrowableOfType(AwsSesQuotaExceededException.class, () -> awsEmailClient.sendSingle(emailContent));
    assertThat(result.getMessage()).contains("Email sending rate exceeded;");
    assertThat(result.getErrorType()).isEqualTo(ErrorType.AWS_SES_SENDING_RATE_EXCEEDED_ERROR);

    // then
    verify(sesClient, times(1)).sendEmail(any(SendEmailRequest.class));
  }

  @Test
  @DisplayName("Send single email; daily sending quota exceeded")
  public void sendSingleTest_Failure_DailySendingQuotaExceeded() {
    // given
    var emailContent = generateSendEmailContent();

    var exception = TooManyRequestsException.builder()
        .awsErrorDetails(
            AwsErrorDetails.builder()
                .errorMessage("Daily message quota exceeded.")
                .errorCode("TooManyRequestsException")
                .serviceName("SesV2")
                .build()
        )
        .statusCode(429)
        .build();
    when(sesClient.sendEmail(any(SendEmailRequest.class))).thenThrow(exception);

    // when
    var result = catchThrowableOfType(AwsSesQuotaExceededException.class, () -> awsEmailClient.sendSingle(emailContent));
    assertThat(result.getMessage()).contains("Email daily quota exceeded;");
    assertThat(result.getErrorType()).isEqualTo(ErrorType.AWS_SES_DAILY_MESSAGE_EXCEEDED_ERROR);

    // then
    verify(sesClient, times(1)).sendEmail(any(SendEmailRequest.class));
  }

  @Test
  @DisplayName("Send single email; unknown TooManyRequestsException")
  public void sendSingleTest_Failure_UnknownTooManyRequestsException() {
    // given
    var emailContent = generateSendEmailContent();

    var exception = TooManyRequestsException.builder()
        .awsErrorDetails(
            AwsErrorDetails.builder()
                .errorMessage("Unknown")
                .errorCode("TooManyRequestsException")
                .serviceName("SesV2")
                .build()
        )
        .statusCode(429)
        .build();
    when(sesClient.sendEmail(any(SendEmailRequest.class))).thenThrow(exception);

    // when
    var result = catchThrowableOfType(AwsException.class, () -> awsEmailClient.sendSingle(emailContent));
    assertThat(result.getMessage()).contains("Email quota exceeded(unknown);");
    assertThat(result.getErrorType()).isEqualTo(ErrorType.AWS_SES_UNKNOWN_QUOTA_ERROR);

    // then
    verify(sesClient, times(1)).sendEmail(any(SendEmailRequest.class));
  }

  @Test
  @DisplayName("Send single email; bad request")
  public void sendSingleTest_Failure_BadRequestException() {
    // given
    var emailContent = generateSendEmailContent();

    var exception = BadRequestException.builder()
        .statusCode(400)
        .build();
    when(sesClient.sendEmail(any(SendEmailRequest.class))).thenThrow(exception);

    // when
    var result = catchThrowableOfType(AwsException.class, () -> awsEmailClient.sendSingle(emailContent));
    assertThat(result.getMessage()).contains("Failed to send email;");
    assertThat(result.getErrorType()).isEqualTo(ErrorType.AWS_SES_CLIENT_ERROR);

    // then
    verify(sesClient, times(1)).sendEmail(any(SendEmailRequest.class));
  }
}