package com.hmg.notification.backends.send;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RecipientGroupException;
import com.hmg.notification.base.domain.send.RecipientGroupCache;
import com.hmg.notification.base.domain.send.excel.ExcelReceiver;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverBatch;
import com.hmg.notification.base.domain.send.excel.ReceiverPage;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class RecipientGroupService {

  private final RecipientGroupCache recipientGroupCache;

  public RecipientGroupService(RecipientGroupCache recipientGroupCache) {
    this.recipientGroupCache = recipientGroupCache;
  }

  public Mono<CreateRecipientGroupSummary> createFileRecipientGroup(ExcelReceiverBatch receiverBatch) {
    UUID groupId = UUID.randomUUID();
    return recipientGroupCache.putRecipients(receiverBatch, groupId)
        .flatMap(count -> recipientGroupCache.putTotalCount(receiverBatch, groupId, count))
        .map(count -> new CreateRecipientGroupSummary(groupId, count));
  }

  public Mono<Long> getTotalCount(UUID groupId, String receiverTypeKey) {
    return recipientGroupCache.getTotalCount(groupId, receiverTypeKey);
  }

  public Mono<Boolean> persistOrCleanUp(UUID groupId, String receiverTypeKey) {
    return recipientGroupCache.persistRecipientGroup(groupId, receiverTypeKey)
        .onErrorResume(throwable -> recipientGroupCache.cleanUp(groupId, receiverTypeKey)
            .flatMap(unused -> recipientGroupCache.unlockGroup(groupId, receiverTypeKey))
            .then(Mono.error(throwable)));
  }

  public Mono<Boolean> cleanUp(UUID groupId, String receiverTypeKey) {
    return recipientGroupCache.cleanUp(groupId, receiverTypeKey);
  }

  public Mono<Boolean> lockRecipientGroup(UUID groupId, String receiverTypeKey, UUID productId, UUID applicationId, UUID recordEntryId) {
    return recipientGroupCache.lockGroup(groupId, receiverTypeKey, productId, applicationId, recordEntryId);
  }

  public Mono<Boolean> unlockRecipientGroup(UUID groupId, String receiverTypeKey) {
    return recipientGroupCache.unlockGroup(groupId, receiverTypeKey);
  }

  public Flux<ExcelReceiver> getRecipients(UUID groupId, String receiverTypeKey, UUID productId, UUID applicationId, UUID recordEntryId) {
    return recipientGroupCache.isLockAccessible(groupId, receiverTypeKey, productId, applicationId, recordEntryId)
        .flatMapMany(result -> {
          if (Boolean.TRUE.equals(result)) {
            return recipientGroupCache.getRecipients(groupId, receiverTypeKey);
          } else {
            return Mono.error(RecipientGroupException.of("Recipient group is locked by other request.",
                ErrorType.BULK_RECIPIENT_GROUP_ALREADY_LOCKED));
          }
        });
  }

  public Mono<ReceiverPage> getRecipients(UUID groupId, String receiverTypeKey, int page, int size) {
    return recipientGroupCache.getRecipientsByPage(groupId, receiverTypeKey, page, size);
  }

  public Mono<ReceiverPage> getRecipientsByRowNum(UUID groupId, String receiverTypeKey, int size, int rowNum) {
    return recipientGroupCache.getRecipientsByOffset(groupId, receiverTypeKey, size, rowNum);
  }

  public Mono<List<String>> getParameterKeys(UUID groupId, String receiverTypeKey) {
    return recipientGroupCache.getParameterKeys(groupId, receiverTypeKey);
  }
}
