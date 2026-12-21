package com.hmg.notification.integration.api.kakaotalk.controller;

import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordEntryResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.send.StopBulkSendRequest;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.kakaotalk.service.BulkSendApiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Tag(name = "bulk-send")
@RequestMapping("/api/v1/kakaotalk/bulk-send")
public class BulkSendApiController {

  private final BulkSendApiService bulkSendApiService;

  public BulkSendApiController(BulkSendApiService bulkSendApiService) {
    this.bulkSendApiService = bulkSendApiService;
  }

  @PatchMapping("/stop")
  public RecordEntryResponse stopBulkRequest(
      @RequestBody @Valid final StopBulkSendRequest body,
      @RequestAttribute("RequestBinding") RequestBinding requestBinding) {
    return bulkSendApiService.closeRequest(requestBinding.productId(), requestBinding.applicationId(), body.recordId());
  }
}
