package com.hmg.notification.integration.consumer.kakaotalk.service;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.kakaotalk.KakaotalkService;
import com.hmg.notification.backends.kakaotalk.NhnKtbClient;
import com.hmg.notification.backends.kakaotalk.model.nhn.send.SendRawMessageRequest;
import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordEntryResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.error.SendMetadataException;
import com.hmg.notification.base.common.ticket.metadata.kakaotalk.KakaotalkRecordEntitySnapshotMetadata;
import com.hmg.notification.base.common.ticket.metadata.kakaotalk.KakaotalkRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.kakaotalk.KakaotalkRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.domain.kakaotalk.pipeline.model.communication.PipelineKakaotalkSendRequestTicket;
import com.hmg.notification.base.domain.kakaotalk.record.KakaotalkRecordService;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordEntryDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordDetailDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordPreEncryptedEntity;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedEntityException;
import com.hmg.notification.integration.consumer.kakaotalk.model.SendTicketReferencePair;
import jakarta.persistence.PersistenceException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;

@Slf4j
@Service
public class KakaotalkNotifierService {

  private final AdminService adminService;
  private final KakaotalkService kakaotalkService;
  private final KakaotalkRecordService recordService;
  private final SendMetadataService sendMetadataService;
  private final NhnKtbClient nhnKtbClient;
  private final EncryptedColumnConverter encryptedColumnConverter;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;

  public KakaotalkNotifierService(
      AdminService adminService,
      KakaotalkService kakaotalkService,
      SendMetadataService sendMetadataService,
      KakaotalkRecordService recordService,
      NhnKtbClient nhnKtbClient,
      EncryptedColumnConverter encryptedColumnConverter,
      DynamicForkJoinPoolManager dynamicForkJoinPoolManager) {
    this.adminService = adminService;
    this.kakaotalkService = kakaotalkService;
    this.sendMetadataService = sendMetadataService;
    this.recordService = recordService;
    this.nhnKtbClient = nhnKtbClient;
    this.encryptedColumnConverter = encryptedColumnConverter;
    this.dynamicForkJoinPoolManager = dynamicForkJoinPoolManager;
  }

  private static final Pattern PHONE_NUMBER_PATTERN = Pattern.compile(
      "^(\\+?\\d{1,3})-(0?\\d{2,3})-(\\d{3,4})-(\\d{4})$|^(0\\d{1,2})-(\\d{3,4})-(\\d{4})$|^(\\+?\\d{1,3})(\\d{11})$|^(0\\d{1,2})(\\d{8})$");

  private static final KakaotalkException KAKAOTALK_INVALID_RECEIVER_NUMBER_FORMAT_EXCEPTION =
      KakaotalkException.of("Invalid receiver number format;", ErrorType.KAKAOTALK_INVALID_RECEIVER_NUMBER_FORMAT_ERROR);

  private static final KakaotalkException BULK_SUBMIT_CLOSED_EXCEPTION =
      KakaotalkException.of("Send request closed;", ErrorType.BULK_SUBMIT_CLOSED_ERROR);

  public List<? extends KakaotalkRecordEntryResult> createRecordEntries(List<CreateKakaotalkRecordEntryDto> createRecordEntries) {
    try {
      return kakaotalkService.createRecordEntry(createRecordEntries);
    } catch (Exception e) {
      log.error("Inserting kakaotalk record entries failed. count={}, e.message={}", createRecordEntries.size(), e.getMessage());
    }
    return null;
  }

  public List<KakaotalkRecordDetailDto> createRecords(List<CreateKakaotalkRecordDto> createRecords) {
    try {
      return recordService.createRecord(createRecords);
    } catch (Exception e) {
      log.error("Inserting kakaotalk records failed. count={}, e.message={}", createRecords.size(), e.getMessage());
    }
    return null;
  }

  public List<KakaotalkRecordDetailDto> createPreEncryptedRecords(List<KakaotalkRecordPreEncryptedEntity> entities) {
    try {
      return recordService.createPreEncryptedRecord(entities);
    } catch (Exception e) {
      log.error("Inserting pre-encrypted kakaotalk records failed. count={}, e.message={}", entities.size(), e.getMessage());
    }
    return null;
  }

  public <TICKET extends RecordTicket> List<SendTicketReferencePair<TICKET, CreateKakaotalkRecordDto>> send(
      List<SendTicketReferencePair<TICKET, CreateKakaotalkRecordDto>> createRecordPairs) throws PersistenceException, EncryptedEntityException {
    return dynamicForkJoinPoolManager.getForkJoinPool().submit(() ->
            createRecordPairs.parallelStream()
                .map(pair ->
                    pair.record().status() == KakaotalkRecordStatusType.REQUEST_ACCEPTED ?
                        pair.withRecord(sendRecord(pair.record())) :
                        pair
                )
                .toList())
        .join();
  }

  public KakaotalkRecordResult send(PipelineKakaotalkSendRequestTicket ticket) {
    var recordEntry = kakaotalkService.createRecordEntry(ticket.applicationId(), ticket.productId(), SendType.PIPELINE);

    var application = adminService.getKakaotalkApplication(ticket.applicationId());

    return kakaotalkService.send(
        ticket.applicationId(),
        ticket.productId(),
        application.channelSenderKey(),
        recordEntry,
        ticket.receiverNumber(),
        ticket.billingKey(),
        ticket.templateId(),
        ticket.parameters(),
        ticket.sectors()
    );
  }

  public CreateKakaotalkRecordDto buildCreateRecord(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      Long collectorId,
      Long recordSequence,
      String receiverNumber,
      String billingKey,
      Map<String, String> parameters,
      ZonedDateTime requestedAt) {
    var now = ZonedDateTime.now();
    var failedReasonBuilder = new StringBuilder();
    // 수신자 정보 검증
    if (!PHONE_NUMBER_PATTERN.matcher(receiverNumber).matches()) {
      failedReasonBuilder.append(KAKAOTALK_INVALID_RECEIVER_NUMBER_FORMAT_EXCEPTION.getMessage());
    }
    try {
      // record entry 메타데이터 획득 및 검증
      var expiredAt = sendMetadataService.getSubmitClosedAt(
          new KakaotalkRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null));
      if (now.isAfter(expiredAt)) {
        failedReasonBuilder.append(BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
      }
    } catch (SendMetadataException e) {
      failedReasonBuilder.append(e.getMessage());
    } catch (Exception e) {
      log.error("Unknown exception occurred - Loading expiredAt. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      failedReasonBuilder.append("Unknown error with expiredAt; ");
    }

    if (StringUtils.hasText(billingKey)) {
      try {
        adminService.validateBillingKey(productId, billingKey);
      } catch (Exception e) {
        log.warn("Unknown exception occurred - Validating billing key. productId={} billingKey={}", productId, billingKey, e);
        failedReasonBuilder.append("Unknown error with billing key; ");
      }
    }

    KakaotalkTemplateResult renderedTemplate = null;
    try {
      // 템플릿 변수 치환 및 검증
      var template = sendMetadataService.getTemplateSnapshot(
          new KakaotalkRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null),
          KakaotalkTemplateDetailDto.class);
      renderedTemplate = KakaotalkService.render(template, parameters);
    } catch (SendMetadataException e) {
      failedReasonBuilder.append(e.getMessage());
    } catch (Exception e) {
      log.error("Unknown exception occurred - Loading template snapshot. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      failedReasonBuilder.append("Unknown error with template; ");
    }

    KakaotalkApplicationResult application = null;
    try {
      application = adminService.getKakaotalkApplicationFromId(applicationId);
    } catch (Exception e) {
      log.error("Unknown exception occurred - Loading kakaotalk application. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      failedReasonBuilder.append("Unknown error with application; ");
    }

    var failedReason = failedReasonBuilder.toString();
    return CreateKakaotalkRecordDto.from(
        productId,
        application != null ? application.applicationId() : null,
        recordEntryId,
        collectorId,
        recordSequence,
        application != null ? application.channelSenderKey() : null,
        receiverNumber,
        billingKey,
        renderedTemplate,
        StringUtils.hasText(failedReason) ? KakaotalkRecordStatusType.REQUEST_FAILED : KakaotalkRecordStatusType.REQUEST_ACCEPTED,
        requestedAt,
        StringUtils.hasText(failedReason) ? failedReason : null,
        StringUtils.hasText(failedReason) ? now : null);
  }

  private CreateKakaotalkRecordDto sendRecord(CreateKakaotalkRecordDto createRecord) {
    String requestId = null;
    Long recipientSeq = null;
    String failedReason = null;
    KakaotalkRecordStatusType nextStatus;

    try {
      var sendRequest = SendRawMessageRequest.singleReceiver(createRecord);
      var sendResponse = nhnKtbClient.send(sendRequest);
      sendResponse.verifySingleSendResult();
      requestId = sendResponse.requestId();
      recipientSeq = sendResponse.sendResults().get(0).recipientSeq();
      nextStatus = KakaotalkRecordStatusType.REQUEST_SUBMITTED;
    } catch (NhnCloudException e) {
      nextStatus = KakaotalkRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (RestClientException e) {
      log.error("RestClientException occurred - Sending Kakaotalk. entryId={} recordSequence={}", createRecord.entryId(), createRecord.recordSequence(), e);
      nextStatus = KakaotalkRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Error; ";
    } catch (Exception e) {
      log.error("Unknown exception occurred - Sending Kakaotalk. entryId={} recordSequence={}", createRecord.entryId(), createRecord.recordSequence(), e);
      nextStatus = KakaotalkRecordStatusType.REQUEST_FAILED;
      failedReason = "Error; ";
    }
    var now = ZonedDateTime.now();
    return createRecord.withSubmitResult(
        requestId,
        recipientSeq,
        requestId != null ? now : null,
        nextStatus,
        failedReason,
        failedReason != null ? now : null
    );
  }

  public <TICKET extends RecordTicket> List<SendTicketReferencePair<TICKET, KakaotalkRecordPreEncryptedEntity>> encryptRecords(
      List<SendTicketReferencePair<TICKET, CreateKakaotalkRecordDto>> pairs) {
    return pairs.stream()
        .map(pair -> SendTicketReferencePair.of(pair.ticket(), pair.record().toEncryptedEntity(encryptedColumnConverter)))
        .toList();
  }

  public <TICKET extends RecordTicket> void putRecordSnapshotMetadata(
      List<SendTicketReferencePair<TICKET, KakaotalkRecordPreEncryptedEntity>> pairs) {
    pairs.forEach(pair -> {
      var encryptedEntity = pair.record();
      sendMetadataService.putRecordSnapshotMetadata(
          new KakaotalkRecordEntitySnapshotMetadata<>(
              pair.ticket().productId(),  // NOTE kakaotalk record는 productId 없음
              encryptedEntity.getApplicationId(),
              encryptedEntity.getUniqueKey().getEntryId(),
              encryptedEntity.getUniqueKey().getCollectorId(),
              encryptedEntity.getUniqueKey().getRecordSequence(),
              encryptedEntity)
      );
    });
  }

  public <TICKET extends RecordTicket> void deleteMetadata(List<TICKET> recordTickets) {
    var recordMetadataList = recordTickets.stream()
        .map(recordTicket -> new KakaotalkRecordMetadata(
            recordTicket.productId(),
            recordTicket.applicationId(),
            recordTicket.recordEntryId(),
            recordTicket.collectorId(),
            recordTicket.recordSequence(),
            null,
            null,
            null))
        .toList();
    sendMetadataService.deleteRecordMetadata(recordMetadataList);
  }
}
