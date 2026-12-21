package com.hmg.notification.backends.kakaotalk.model.nhn;

import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordEntryResult;
import com.hmg.notification.base.common.ticket.metadata.kakaotalk.KakaotalkRecordEntryMetadata;
import com.hmg.notification.base.domain.kakaotalk.record.KakaotalkRecordService;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.UpdateKakaotalkRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class KakaotalkBulkSendService {

  private final SendMetadataService sendMetadataService;
  private final KakaotalkRecordService recordService;

  public KakaotalkBulkSendService(SendMetadataService sendMetadataService, KakaotalkRecordService kakaotalkRecordService) {
    this.sendMetadataService = sendMetadataService;
    this.recordService = kakaotalkRecordService;
  }


  public KakaotalkRecordEntryResult closeRequest(UUID productId, UUID applicationId, UUID recordEntryId) {
    var now = ZonedDateTime.now();
    var recordEntry = recordService.getEntry(applicationId, recordEntryId);
    var newRequestClosedAt = recordEntry.requestClosedAt().isAfter(now) ? now : recordEntry.requestClosedAt();
    var newSubmitClosedAt = recordEntry.submitClosedAt().isAfter(now) ? now : recordEntry.submitClosedAt();
    var recordEntryMetadata = new KakaotalkRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null);
    sendMetadataService.putRequestClosedAt(recordEntryMetadata, newRequestClosedAt);
    sendMetadataService.putSubmitClosedAt(recordEntryMetadata, newSubmitClosedAt);
    return recordService.updateRecordEntry(
        UpdateKakaotalkRecordEntryClosedAtDto.builder()
            .entryId(recordEntryId)
            .requestClosedAt(newRequestClosedAt)
            .submitClosedAt(newSubmitClosedAt)
            .build()
    );
  }
}
