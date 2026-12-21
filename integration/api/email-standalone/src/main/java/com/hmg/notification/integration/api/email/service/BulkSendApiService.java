package com.hmg.notification.integration.api.email.service;

import static com.hmg.notification.integration.api.email.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.email.EmailBulkSendService;
import com.hmg.notification.integration.api.email.model.communication.record.RecordEntryResponse;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BulkSendApiService {

  private final EmailBulkSendService emailBulkSendService;

  public BulkSendApiService(EmailBulkSendService emailBulkSendService) {
    this.emailBulkSendService = emailBulkSendService;
  }

  public RecordEntryResponse closeRequest(UUID productId, UUID applicationId, UUID recordEntryId) {
    var recordEntry = emailBulkSendService.closeRequest(productId, applicationId, recordEntryId);
    return toResponse(recordEntry);
  }
}
