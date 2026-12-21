package com.hmg.notification.backends.email;

import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplicationResult;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.backends.email.model.vo.SendEmailWithContentsAndAttachmentsRequest;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplication;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachment;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.email.webhook.EmailWebhookService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Primary
@Profile("mock")
@Validated
@Service
public class MockEmailService extends EmailService {

  MockEmailService(
      @NonNull AwsEmailClient awsEmailClient,
      @NonNull AwsS3Client awsS3Client,
      @NonNull EmailTemplateService emailTemplateService,
      @NonNull EmailRecordService emailRecordService,
      @NonNull EmailWebhookService emailWebhookService,
      @NonNull ResourceSectorService resourceSectorService,
      @NonNull SimpleCacheRepository simpleCacheRepository) {
    super(
        awsEmailClient,
        awsS3Client,
        emailTemplateService,
        emailRecordService,
        emailWebhookService,
        resourceSectorService,
        simpleCacheRepository);
  }


  public String sendWithoutSave(
      @NotNull EmailApplicationResult application,
      @NotNull @Email final String toEmail,
      final String toName,
      @NotBlank final String subject,
      final String text,
      @NotBlank final String html,
      @NotNull final EmailDeliveryType emailDeliveryType,
      final List<? extends EmailPayloadAttachment> contents,
      final List<? extends EmailPayloadAttachment> attachments,
      final Boolean dryRun) {
    var request = SendEmailWithContentsAndAttachmentsRequest.builder()
        .fromArn(application.fromArn())
        .configurationSet(application.applicationId().toString())
        .fromEmail(application.fromEmail())
        .fromName(application.fromName())
        .toEmail(toEmail)
        .toName(toName)
        .subject(subject)
        .text(text)
        .html(html)
        .deliveryType(emailDeliveryType)
        .payloadContents(Streams.of(contents).map(this::toSendEmailContent).toList())
        .payloadAttachments(Streams.of(attachments).map(this::toSendEmailAttachment).toList())
        .build();
    return awsEmailClient.sendSingle(request, dryRun);
  }
}
