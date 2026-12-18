package com.hmg.notification.base.domain.send.excel;

import java.util.List;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import reactor.core.publisher.Flux;

public record ExcelReceiverBatch(
    Flux<ExcelReceiver> receiverFlux,
    ExcelReceiverType receiverType,
    AtomicReference<List<String>> parameterKeys,
    int totalCount) {

  public record Lock(UUID productId, UUID applicationId, UUID recordEntryId) {

  }

  public String getChunkKey(UUID groupId, long chunkIndex) {
    return getChunkKey(groupId, receiverType.getKeyName(), chunkIndex);
  }

  public static String getChunkKey(UUID groupId, String receiverTypeKey, long chunkIndex) {
    return new StringJoiner(":")
        .add("recipient")
        .add(receiverTypeKey)
        .add(groupId.toString())
        .add(String.valueOf(chunkIndex))
        .toString();
  }

  public String getLastChunkIndexKey(UUID groupId) {
    return getLastChunkIndexKey(groupId, receiverType.getKeyName());
  }

  public static String getLastChunkIndexKey(UUID groupId, String receiverTypeKey) {
    return new StringJoiner(":")
        .add("recipient")
        .add(receiverTypeKey)
        .add(groupId.toString())
        .add("lastChunkIndex")
        .toString();
  }

  public String getParameterKeysKey(UUID groupId) {
    return getParameterKeysKey(groupId, receiverType.getKeyName());
  }

  public static String getParameterKeysKey(UUID groupId, String receiverTypeKey) {
    return new StringJoiner(":")
        .add("recipient")
        .add(receiverTypeKey)
        .add(groupId.toString())
        .add("parameterKeys")
        .toString();
  }

  public String getCountKey(UUID groupId) {
    return getCountKey(groupId, receiverType.getKeyName());
  }

  public static String getCountKey(UUID groupId, String receiverTypeKey) {
    return new StringJoiner(":")
        .add("recipient")
        .add(receiverTypeKey)
        .add(groupId.toString())
        .add("totalCount")
        .toString();
  }

  public String getLockKey(UUID groupId) {
    return getLockKey(groupId, receiverType.getKeyName());
  }

  public static String getLockKey(UUID groupId, String receiverTypeKey) {
    return new StringJoiner(":")
        .add("recipient")
        .add(receiverTypeKey)
        .add(groupId.toString())
        .add("lock")
        .toString();
  }
}
