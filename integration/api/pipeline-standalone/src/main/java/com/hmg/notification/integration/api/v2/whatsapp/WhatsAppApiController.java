package com.hmg.notification.integration.api.v2.whatsapp;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppBulkSendContinuousRequest;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppBulkSendInitialRequest;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppBulkSendResponse;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppSendRequest;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppSendResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v2/send/whatsapp")
@Tag(name = "Send WhatsApp Message")
@SecurityRequirements(
    {@SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
        @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
        @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class WhatsAppApiController {

  private final WhatsAppApiService service;

  public WhatsAppApiController(WhatsAppApiService service) {
    this.service = service;
  }

  @PostMapping("/single/templates/{templateId}/{language}")
  public WhatsAppSendResponse send(
      @PathVariable("templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @PathVariable("language") @Enum(message = "[Path Variable] {language} must be one of enumerated value", clazz = WhatsAppTemplateLanguage.class) final String language,
      @RequestBody @NotNull(message = "[Request Body] {body} must be given") final WhatsAppSendRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v2/whatsapp/send/single/templates/{} RequestBinding={} body={}",
        templateId,
        requestBinding,
        body);

    final var result = service.sendSingle(
        requestBinding.applicationId(),
        UUID.fromString(templateId),
        EnumUtils.getEnumIgnoreCase(WhatsAppTemplateLanguage.class, language),
        body);

    log.debug(
        "Send with template succeeded; {}",
        result);

    return result;
  }

  @PostMapping("/bulk/initial")
  public WhatsAppBulkSendResponse sendBulk(
      @RequestBody @NotNull(message = "[Request Body] {body} must be given") final WhatsAppBulkSendInitialRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v2/whatsapp/send/bulk/initial RequestBinding={} body={}",
        requestBinding,
        body);

    final var result = WhatsAppBulkSendResponse.of(service.sendBulkInitial(
        requestBinding.applicationId(),
        body));

    log.debug(
        "Send bulk with template id succeeded; {}",
        result);
    return result;
  }

  @PostMapping("/bulk/continuous")
  public WhatsAppBulkSendResponse sendBulkContinuous(
      @RequestBody @NotNull(message = "[Request Body] {body} must be given") final WhatsAppBulkSendContinuousRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v2/whatsapp/send/bulk/continuous RequestBinding={} body={}",
        requestBinding,
        body);

    final var result = WhatsAppBulkSendResponse.of(service.sendBulkContinuous(
        requestBinding.applicationId(),
        body));

    log.debug(
        "Send bulk with record entry id succeeded; {}",
        result);
    return result;
  }

}
