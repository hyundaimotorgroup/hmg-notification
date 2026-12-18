package com.hmg.notification.modules.csp.infobip;

import tools.jackson.databind.ObjectMapper;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppSendParameter;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.InfobipException;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.common.error.WhatsAppException;
import com.hmg.notification.modules.csp.infobip.mapper.RcsContentMapper;
import com.hmg.notification.modules.csp.infobip.mapper.WhatsAppTemplateMapper;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateInfobipApiRequest;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateStructure;
import com.hmg.notification.modules.csp.infobip.model.dto.RcsInfobipSendResponse;
import com.hmg.notification.modules.csp.infobip.model.dto.WhatsAppInfobipSendResponse;
import com.infobip.ApiException;
import com.infobip.ApiExceptionDetails.Violation;
import com.infobip.model.RcsMessage;
import com.infobip.model.RcsMessageRequest;
import com.infobip.model.RcsToDestination;
import com.infobip.model.WhatsAppAuthenticationTemplatePublicApiRequest;
import com.infobip.model.WhatsAppBulkMessage;
import com.infobip.model.WhatsAppCategory;
import com.infobip.model.WhatsAppLanguage;
import com.infobip.model.WhatsAppTemplateApiResponse;
import com.infobip.model.WhatsAppTemplateEditPublicApiRequest;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class InfobipApiClient {

  private final InfobipApiFactory infobipApiFactory;
  private final ObjectMapper objectMapper;

  public WhatsAppTemplateApiResponse createWhatsAppTemplate(
      final String sender,
      final String credentialKey,
      final String category,
      final String name,
      final String language,
      final WhatsAppTemplateStructure structure) {
    final var request = WhatsAppCategory.AUTHENTICATION.getValue().equals(category)
        ? new WhatsAppAuthenticationTemplatePublicApiRequest()
        .structure(WhatsAppTemplateMapper.toWhatsAppAuthenticationTemplateStructureApiData(structure))
        .name(name)
        .language(WhatsAppLanguage.fromValue(language))
        : new WhatsAppTemplateInfobipApiRequest(category)
            .name(name)
            .language(WhatsAppLanguage.fromValue(language))
            .structure(WhatsAppTemplateMapper.toWhatsAppDefaultTemplateStructureApiData(structure));

    try {
      return infobipApiFactory.getWhatsappClient(credentialKey).createWhatsAppTemplate(sender, request).execute();
    } catch (ApiException e) {
      String description = getDescription(e);

      log.warn("Failed to register the Template API from Infobip WhatsApp. sender: {}, reason: {}",
          sender, description);

      throw InfobipException.of(String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), description), ErrorType.WHATSAPP_COMMON_VENDOR_FAILED);
    }
  }

  public WhatsAppTemplateApiResponse editWhatsappTemplate(
      final String sender,
      final String credentialKey,
      final String vendorTemplateId,
      final String category,
      final WhatsAppTemplateStructure structure) {
    final var structureApiData = WhatsAppCategory.AUTHENTICATION.getValue().equals(category)
        ? WhatsAppTemplateMapper.toWhatsAppAuthenticationTemplateStructureApiData(structure)
        : WhatsAppTemplateMapper.toWhatsAppDefaultTemplateStructureApiData(structure);

    final var request = new WhatsAppTemplateEditPublicApiRequest()
        .category(WhatsAppCategory.fromValue(category))
        .structure(structureApiData);

    try {
      return infobipApiFactory.getWhatsappClient(credentialKey).editWhatsappTemplate(sender, vendorTemplateId, request).execute();
    } catch (ApiException e) {
      String description = getDescription(e);

      log.warn("Failed to update the Template API from Infobip WhatsApp. sender: {}, vendorTemplateId: {}, reason: {}",
          sender, vendorTemplateId, description);

      throw InfobipException.of(String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), description), ErrorType.WHATSAPP_COMMON_VENDOR_FAILED);
    }
  }

  public WhatsAppTemplateApiResponse getWhatsAppTemplate(
      final String sender,
      final String credentialKey,
      final String vendorTemplateId
  ) {
    try {
      return infobipApiFactory.getWhatsappClient(credentialKey).getWhatsappTemplate(sender, vendorTemplateId).execute();
    } catch (ApiException e) {
      String description = getDescription(e);

      log.warn("Failed to get the Template API from Infobip WhatsApp. sender: {}, vendorTemplateId: {}, reason: {}",
          sender, vendorTemplateId, description);

      throw InfobipException.of(String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), description), ErrorType.WHATSAPP_COMMON_VENDOR_FAILED);
    }
  }

  public void deleteWhatsAppTemplate(
      final String sender,
      final String credentialKey,
      final String name
  ) {
    try {
      infobipApiFactory.getWhatsappClient(credentialKey).deleteWhatsAppTemplate(sender, name).execute();
    } catch (ApiException e) {
      String description = getDescription(e);

      log.warn("Failed to delete the Template API from Infobip WhatsApp. sender: {}, name: {}, reason: {}",
          sender, name, description);

      throw InfobipException.of(String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), description), ErrorType.WHATSAPP_COMMON_VENDOR_FAILED);
    }
  }

  public WhatsAppInfobipSendResponse sendWhatsAppMessage(
      final String credentialKey,
      final String templateName,
      final String sender,
      final String recipientNumber,
      final WhatsAppSendParameter parameter,
      final WhatsAppTemplateLanguage language) {
    try {
      final var request = new WhatsAppBulkMessage().addMessagesItem(
          parameter.toInfobipRequest(sender, recipientNumber, templateName, language)
      );

      final var response = infobipApiFactory.getWhatsappClient(credentialKey)
          .sendWhatsAppTemplateMessage(request).execute();
      log.info("Sent WhatsApp message. bulkId: {}", response.getBulkId());

      return WhatsAppInfobipSendResponse.of(response.getBulkId(), response.getMessages().getFirst());
    } catch (final ApiException e) {
      log.warn("Send WhatsApp template message failed.", e);
      throw WhatsAppException.of(
          "Send WhatsApp template message failed; " + buildErrorDescription(e, NotificationType.WHATSAPP),
          ErrorType.WHATSAPP_SEND_TEMPLATE_MESSAGE_VENDOR_FAILED,
          e);
    }
  }

  public RcsInfobipSendResponse sendRcsMessage(
      final String credentialKey,
      final String sender,
      final RcsContent rcsContent,
      final String recipientNumber) {
    try {
      final var request = new RcsMessageRequest().addMessagesItem(
          new RcsMessage()
              .sender(sender)
              .content(RcsContentMapper.toRcsMessageContent(rcsContent))
              .addDestinationsItem(new RcsToDestination().to(recipientNumber)));

      final var response = infobipApiFactory.getRcsClient(credentialKey)
          .sendRcsMessages(request).execute();
      log.info("Sent RCS message. bulkId: {}", response.getBulkId());

      return RcsInfobipSendResponse.of(response.getBulkId(), response.getMessages().getFirst());

    } catch (final ApiException e) {
      log.warn("Send rcs message failed.", e);
      throw RcsException.of(
          "Send rcs message failed; " + buildErrorDescription(e, NotificationType.RCS),
          ErrorType.RCS_SEND_MESSAGE_VENDOR_FAILED,
          e);
    }
  }

  private String buildErrorDescription(final ApiException e, final NotificationType notificationType) {
    log.error("{} Infobip API error occurred", notificationType);
    final var error = e.details();
    if (error == null) {
      return e.getMessage();
    }
    if (error.getViolations() == null || error.getViolations().isEmpty()) {
      return error.getDescription();
    }
    final var violations = error.getViolations().stream()
        .map(v -> v.getProperty() != null ? v.getProperty() + ": " + v.getViolation() : v.getViolation())
        .collect(Collectors.joining(", "));
    return error.getDescription() + " [" + violations + "]";
  }

  private String getDescription(ApiException exception) {
    if (Objects.isNull(exception.details())) {
      return exception.getMessage();
    }

    if (Objects.isNull(exception.details().getViolations())) {
      return exception.details().getDescription();
    }

    return exception.details().getViolations().stream()
        .map(Violation::getViolation)
        .collect(Collectors.joining(", "));
  }
}
