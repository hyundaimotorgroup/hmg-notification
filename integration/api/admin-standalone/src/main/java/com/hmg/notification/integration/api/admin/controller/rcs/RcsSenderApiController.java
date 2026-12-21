package com.hmg.notification.integration.api.admin.controller.rcs;

import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.rcs.RcsSenderResponse;
import com.hmg.notification.integration.api.admin.service.RcsAdminApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/v2/management/rcs/senders")
@RequiredArgsConstructor
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class RcsSenderApiController {

  private final RcsAdminApiService adminApiService;

  @GetMapping
  @Operation(summary = "Get RCS senders")
  public List<RcsSenderResponse> getRcsSednerList(
      @RequestParam(name = "senderNumber", required = false) final String senderNumber,
      @RequestParam(name = "brand", required = false) String brand,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug("GET /api/v2/management/rcs/senders; senderNumber={}, brand={}, requestBinding={}", senderNumber, brand, requestBinding);

    var response = adminApiService.getRcsSenderList(
        requestBinding.productId(),
        requestBinding.region(),
        requestBinding.sectors(),
        senderNumber,
        brand
    );

    log.debug("Get senders succeeded; {}", response);

    return response;
  }

}
