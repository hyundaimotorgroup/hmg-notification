package com.hmg.notification.integration.api.push.controller;

import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.push.model.communication.publish.StopBulkSendRequest;
import com.hmg.notification.integration.api.push.model.communication.record.RecordEntryResponse;
import com.hmg.notification.integration.api.push.service.BulkSendApiService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Tag(name = "bulk-send")
@RequestMapping("/api/v1/push/bulk-send")
@RequiredArgsConstructor
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)
})
public class BulkSendApiController {

  private final BulkSendApiService bulkSendApiService;

  @PatchMapping("/stop")
  public RecordEntryResponse stopBulkSend(
      @RequestBody @Valid final StopBulkSendRequest body,
      @RequestAttribute("RequestBinding") RequestBinding requestBinding
  ) {
    return bulkSendApiService.closeRequest(requestBinding.productId(), requestBinding.applicationId(), body.recordId());
  }

}
