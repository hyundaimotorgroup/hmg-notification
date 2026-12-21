package com.hmg.notification.integration.api.admin.controller.whatsapp;

import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.whatsapp.WhatsAppSenderResponse;
import com.hmg.notification.integration.api.admin.service.WhatsAppAdminApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// TODO: delete - migrated to kakaotalk-standalone
@Slf4j
@RestController
@Tag(name = "Sender")
@RequestMapping("/api/v2/management/whatsapp/senders")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class WhatsAppSenderApiController {

  private final WhatsAppAdminApiService adminApiService;

  public WhatsAppSenderApiController(@NonNull final WhatsAppAdminApiService adminApiService) {
    this.adminApiService = adminApiService;
  }

  @GetMapping
  @Operation(summary = "Get WhatsApp senders")
  public List<WhatsAppSenderResponse> getWhatsAppSenderList(
      @RequestParam(name = "businessAccountId", required = false) final String businessAccountId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v2/management/whatsapp/senders");

    var response = adminApiService.getWhatsAppSenderList(
        requestBinding.productId(),
        businessAccountId,
        requestBinding.region(),
        requestBinding.sectors()
    );

    log.debug("Get senders succeeded; {}", response);

    return response;
  }
}
