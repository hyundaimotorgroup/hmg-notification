package com.hmg.notification.integration.api.push.service;

import static com.hmg.notification.integration.api.push.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.push.PushBulkSendService;
import com.hmg.notification.integration.api.push.model.communication.record.RecordEntryResponse;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BulkSendApiService {

  private final PushBulkSendService pushBulkSendService;

  public BulkSendApiService(PushBulkSendService pushBulkSendService) {
    this.pushBulkSendService = pushBulkSendService;
  }

  public RecordEntryResponse closeRequest(UUID productId, UUID applicationId, UUID recordEntryId) {
    var recordEntry = pushBulkSendService.closeRequest(productId, applicationId, recordEntryId);
    return toResponse(recordEntry);
  }
}
