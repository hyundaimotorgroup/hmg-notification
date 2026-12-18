package com.hmg.notification.integration.api.send.service;

import com.hmg.notification.backends.send.RecipientGroupService;
import com.hmg.notification.base.domain.send.excel.ExcelReceiver;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverBatch;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import com.hmg.notification.base.domain.send.excel.ReceiverPage;
import com.hmg.notification.integration.api.send.model.communication.FileRecipientGroupResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
public class RecipientApiService {

  private final ExcelFileReader excelFileReader;
  private final RecipientGroupService recipientGroupService;

  public RecipientApiService(
      ExcelFileReader saxFileReader,
      RecipientGroupService recipientGroupService) {
    this.excelFileReader = saxFileReader;
    this.recipientGroupService = recipientGroupService;
  }

  public Mono<FileRecipientGroupResponse> createRecipientGroupFromFile(
      MultipartFile file, ExcelReceiverType receiverType) {
    return Mono.fromCallable(() -> {
          Path tempPath = Files.createTempFile("recipient_", ".xlsx");
          file.transferTo(tempPath);
          return tempPath;
        })
        .subscribeOn(Schedulers.boundedElastic())
        .flatMap(tempPath -> {
          var excelReceiverBatch = extractExcelReceivers(tempPath, receiverType);
          return createRecipientGroup(excelReceiverBatch)
              .doFinally(signalType -> {
                try { Files.deleteIfExists(tempPath); }
                catch (IOException e) { log.warn("Failed to delete temp file", e); }
              });
        });
  }

  public ExcelReceiverBatch extractExcelReceivers(Path filePath, ExcelReceiverType receiverType) {
    return excelFileReader.parseExcel(filePath, receiverType);
  }

  public Mono<FileRecipientGroupResponse> createRecipientGroup(ExcelReceiverBatch receiverBatch) {
    return recipientGroupService.createFileRecipientGroup(receiverBatch)
        .map(recipientGroupSummary -> FileRecipientGroupResponse.builder()
            .groupId(recipientGroupSummary.groupId())
            .count(recipientGroupSummary.count())
            .build());
  }

  public Mono<ExcelReceiverBatch> getReceiverBatch(UUID groupId, String receiverTypeKey, UUID productId, UUID applicationId, UUID recordEntryId) {
    Flux<ExcelReceiver> receiverFlux = recipientGroupService.getRecipients(groupId, receiverTypeKey, productId, applicationId, recordEntryId);
    return Mono.zip(recipientGroupService.getParameterKeys(groupId, receiverTypeKey),
            recipientGroupService.getTotalCount(groupId, receiverTypeKey))
        .flatMap(tuple -> {
          List<String> parameterKeys = tuple.getT1();
          Long totalCount = tuple.getT2();
          return Mono.just(
              new ExcelReceiverBatch(
                  receiverFlux,
                  ExcelReceiverType.getReceiverType(receiverTypeKey),
                  new AtomicReference<>(parameterKeys),
                  totalCount.intValue())
          );
        });
  }

  public Mono<Boolean> cleanUpRecipientGroup(UUID groupId, String receiverTypeKey) {
    return recipientGroupService.cleanUp(groupId, receiverTypeKey);
  }

  public Mono<Long> getTotalCount(UUID groupId, String receiverTypeKey) {
    return recipientGroupService.getTotalCount(groupId, receiverTypeKey);
  }

  public Mono<ReceiverPage> getReceiverPage(UUID groupId, String receiverTypeKey, int page, int size) {
    return recipientGroupService.getRecipients(groupId, receiverTypeKey, page, size);
  }

  public Mono<ReceiverPage> getReceiverPageByRowNum(UUID groupId, String receiverTypeKey, int size, int rowNum) {
    return recipientGroupService.getRecipientsByRowNum(groupId, receiverTypeKey, size, rowNum);
  }

  public Mono<List<String>> getParameterKeys(UUID groupId, String receiverTypeKey) {
    return recipientGroupService.getParameterKeys(groupId, receiverTypeKey);
  }
}
