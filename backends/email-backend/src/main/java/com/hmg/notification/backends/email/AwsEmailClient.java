package com.hmg.notification.backends.email;

import static org.springframework.http.MediaType.APPLICATION_PDF_VALUE;
import static org.springframework.http.MediaType.IMAGE_GIF_VALUE;
import static org.springframework.http.MediaType.IMAGE_JPEG_VALUE;
import static org.springframework.util.MimeTypeUtils.IMAGE_PNG_VALUE;
import static org.springframework.util.MimeTypeUtils.TEXT_HTML_VALUE;
import static org.springframework.util.MimeTypeUtils.TEXT_PLAIN_VALUE;

import com.hmg.notification.backends.email.model.vo.SendEmailWithContentsAndAttachmentsRequest;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.AwsSesQuotaExceededException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsSesClientFactory;
import jakarta.activation.DataHandler;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Properties;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.EmailContent;
import software.amazon.awssdk.services.sesv2.model.RawMessage;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;
import software.amazon.awssdk.services.sesv2.model.SesV2Exception;
import software.amazon.awssdk.services.sesv2.model.TooManyRequestsException;

@Slf4j
@Component
class AwsEmailClient {

  private static final Session DEFAULT_SESSION = Session.getDefaultInstance(new Properties());
  private static final String MESSAGE_ID_HEADER = "Message-ID";
  private static final String MAXIMUM_SENDING_RATE_EXCEEDED_MESSAGE = "Maximum sending rate exceeded.";
  private static final String DAILY_MESSAGE_QUOTA_EXCEEDED_MESSAGE = "Daily message quota exceeded.";

  private final AwsSesClientFactory sesClientFactory;

  public AwsEmailClient(@NonNull final AwsSesClientFactory sesClientFactory) {
    this.sesClientFactory = sesClientFactory;
  }

  protected static SdkBytes generateMimeMessage(
      final SendEmailWithContentsAndAttachmentsRequest emailContent) {
    try {
      log.debug("###### Start building MIME message body ######");
      var text = new MimeBodyPart();
      text.setContent(emailContent.text(), TEXT_PLAIN_VALUE + "; charset=\"utf-8\"");

      var html = new MimeBodyPart();
      html.setContent(emailContent.html(), TEXT_HTML_VALUE + "; charset=\"utf-8\"");

      var mailBody = new MimeMultipart("alternative");
      mailBody.addBodyPart(text);
      mailBody.addBodyPart(html);

      var mailBodyWrapper = new MimeBodyPart();
      mailBodyWrapper.setContent(mailBody);

      var related = new MimeMultipart("related");
      related.addBodyPart(mailBodyWrapper);

      log.debug("###### Try to make related #######");
      var inputStreams = new ArrayList<InputStream>();
      if (CollectionUtils.isNotEmpty(emailContent.payloadContents())) {
        for (var singleContent : emailContent.payloadContents()) {
          log.debug("###### Content : {} ######", singleContent);
          var content = new MimeBodyPart();
          var inputStream = singleContent.is();
          inputStreams.add(inputStream);
          var dataSource =
              new ByteArrayDataSource(inputStream, parseMimeType(singleContent.filename()));
          content.setDataHandler(new DataHandler(dataSource));
          content.setFileName(singleContent.filename());
          content.setContentID(singleContent.filename());
          content.setDisposition("inline");
          related.addBodyPart(content);
        }
      }

      if (CollectionUtils.isNotEmpty(emailContent.personalContents())) {
        for (var singleContent : emailContent.personalContents()) {
          log.debug("###### Content : {} ######", singleContent);
          var content = new MimeBodyPart();
          var inputStream = singleContent.getInputStream();
          inputStreams.add(inputStream);
          var dataSource =
              new ByteArrayDataSource(inputStream, singleContent.getContentType());
          content.setDataHandler(new DataHandler(dataSource));
          content.setFileName(singleContent.getOriginalFilename());
          content.setContentID(singleContent.getOriginalFilename());
          content.setDisposition("inline");
          related.addBodyPart(content);
        }
      }
      var relatedWrapper = new MimeBodyPart();
      relatedWrapper.setContent(related);

      var mixed = new MimeMultipart("mixed");
      mixed.addBodyPart(relatedWrapper);

      log.debug("###### Try to make attachment ######");
      if (CollectionUtils.isNotEmpty(emailContent.payloadAttachments())) {
        for (var singleAttachment : emailContent.payloadAttachments()) {
          log.debug("###### Attachment: {} ######", singleAttachment);
          var attachment = new MimeBodyPart();
          var inputStream = singleAttachment.is();
          inputStreams.add(inputStream);
          var dataSource =
              new ByteArrayDataSource(inputStream, parseMimeType(singleAttachment.filename()));
          attachment.setDataHandler(new DataHandler(dataSource));
          attachment.setFileName(singleAttachment.filename());
          mixed.addBodyPart(attachment);
        }
      }

      if (CollectionUtils.isNotEmpty(emailContent.personalAttachments())) {
        for (var singleAttachment : emailContent.personalAttachments()) {
          log.debug("###### Attachment : {} ######", singleAttachment);
          var attachment = new MimeBodyPart();
          var inputStream = singleAttachment.getInputStream();
          inputStreams.add(inputStream);
          var dataSource =
              new ByteArrayDataSource(
                  inputStream,
                  parseMimeType(singleAttachment.getOriginalFilename()));
          attachment.setDataHandler(new DataHandler(dataSource));
          attachment.setFileName(singleAttachment.getOriginalFilename());
          mixed.addBodyPart(attachment);
        }
      }

      var message = new MimeMessage(DEFAULT_SESSION);
      message.setSubject(emailContent.subject());
      message.setFrom(new InternetAddress(emailContent.fromEmail(), emailContent.fromName()));
      message.setRecipient(
          Message.RecipientType.TO,
          new InternetAddress(emailContent.toEmail(), emailContent.toName()));
      message.setContent(mixed);
      message.setHeader(MESSAGE_ID_HEADER, emailContent.messageId());

      try (var bos = new ByteArrayOutputStream()) {
        message.writeTo(bos);

        log.debug("###### End building MIME message body ######");
        return SdkBytes.fromByteArray(bos.toByteArray());
      } finally {
        for (var inputStream : inputStreams) {
          inputStream.close();
        }
      }
    } catch (MessagingException | IOException e) {
      log.error("Building MIME message failed; messageId={}", emailContent.messageId(), e);
      throw AwsException.of(
          "Failed to build MIME message",
          ErrorType.AWS_SES_REQUEST_BUILD_ERROR,
          e);
    }
  }

  private static String parseMimeType(final String filename) {
    var filenameSplits = StringUtils.split(filename, ".");
    var fileExtension =
        StringUtils.upperCase(StringUtils.strip(filenameSplits[filenameSplits.length - 1]));
    return switch (fileExtension) {
      case "XLS" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
      case "PDF" -> APPLICATION_PDF_VALUE;
      case "PNG" -> IMAGE_PNG_VALUE;
      case "JPG", "JPEG" -> IMAGE_JPEG_VALUE;
      case "GIF" -> IMAGE_GIF_VALUE;
      default -> TEXT_PLAIN_VALUE;
    };
  }

  public String sendSingle(final SendEmailWithContentsAndAttachmentsRequest sendSingleEmail) {
    var data = generateMimeMessage(sendSingleEmail);
    var rawMessage = RawMessage.builder().data(data).build();
    var content = EmailContent.builder().raw(rawMessage).build();
    var request = SendEmailRequest.builder()
        .configurationSetName(sendSingleEmail.configurationSet())
        .content(content)
        .build();

    try {
      var response = sesClientFactory.getClient(sendSingleEmail.fromArn()).sendEmail(request);

      return response.messageId();
    } catch (TooManyRequestsException e) {
      var awsErrorMessage = e.awsErrorDetails().errorMessage();
      log.error("[Email failed] AWS SES quota exceeded; awsErrorMessage: {} sendSingleEmail: {}", awsErrorMessage, sendSingleEmail, e);
      if (awsErrorMessage.startsWith(MAXIMUM_SENDING_RATE_EXCEEDED_MESSAGE)) {
        throw AwsSesQuotaExceededException.sendingRateExceeded(
            "Email sending rate exceeded; " + sendSingleEmail, e);
      } else if (awsErrorMessage.startsWith(DAILY_MESSAGE_QUOTA_EXCEEDED_MESSAGE)) {
        throw AwsSesQuotaExceededException.dailyQuotaExceeded(
            "Email daily quota exceeded; " + sendSingleEmail, e);
      }
      throw AwsException.of(
          "Email quota exceeded(unknown); " + sendSingleEmail,
          ErrorType.AWS_SES_UNKNOWN_QUOTA_ERROR, e);
    } catch (SesV2Exception e) {
      log.debug("[Email failed] Send email via AWS SES failed; sendSingleEmail: {}", sendSingleEmail, e);
      throw AwsException.of(
          "Failed to send email; " + sendSingleEmail, ErrorType.AWS_SES_CLIENT_ERROR, e);
    }
  }

  public String sendSingle(final SendEmailWithContentsAndAttachmentsRequest sendSingleEmail,
      Boolean mocking) {
    return sendSingle(sendSingleEmail);
  }
}
