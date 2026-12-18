package com.hmg.notification.integration.api.kakaotalk.service;

import static com.hmg.notification.integration.api.kakaotalk.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.kakaotalk.model.nhn.KakaotalkBulkSendService;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordEntryResponse;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BulkSendApiService {

  private final KakaotalkBulkSendService kakaotalkBulkSendService;

  public BulkSendApiService(KakaotalkBulkSendService kakaotalkBulkSendService) {
    this.kakaotalkBulkSendService = kakaotalkBulkSendService;
  }

  public RecordEntryResponse closeRequest(UUID productId, UUID applicationId, UUID recordEntryId) {
    var recordEntry = kakaotalkBulkSendService.closeRequest(productId, applicationId, recordEntryId);
    return toResponse(recordEntry);
  }
}
