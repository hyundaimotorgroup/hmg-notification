package com.hmg.notification.integration.api.sms.service;

import static com.hmg.notification.integration.api.sms.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.sms.SmsBulkSendService;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordEntryResponse;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BulkSendApiService {

  private final SmsBulkSendService smsBulkSendService;

  public BulkSendApiService(SmsBulkSendService smsBulkSendService) {
    this.smsBulkSendService = smsBulkSendService;
  }

  public RecordEntryResponse closeRequest(UUID productId, UUID applicationId, UUID recordEntryId) {
    var recordEntry = smsBulkSendService.closeRequest(productId, applicationId, recordEntryId);
    return toResponse(recordEntry);
  }
}
