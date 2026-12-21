package com.hmg.notification.base.domain.push.record;

import static com.hmg.notification.base.common.utils.LambdaUtils.function;
import static com.hmg.notification.base.common.utils.LambdaUtils.tuples;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordHistoryUpdateReadDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordHistoryUpdateResultDetailDto;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.ErrorCause;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch._types.OpType;
import org.opensearch.client.opensearch._types.OpenSearchException;
import org.opensearch.client.opensearch._types.Result;
import org.opensearch.client.opensearch._types.SortOptions;
import org.opensearch.client.opensearch._types.SortOrder;
import org.opensearch.client.opensearch._types.query_dsl.BoolQuery;
import org.opensearch.client.opensearch._types.query_dsl.BoolQuery.Builder;
import org.opensearch.client.opensearch._types.query_dsl.Query;
import org.opensearch.client.opensearch.core.BulkRequest;
import org.opensearch.client.opensearch.core.CountRequest;
import org.opensearch.client.opensearch.core.IndexRequest;
import org.opensearch.client.opensearch.core.SearchRequest;
import org.opensearch.client.opensearch.core.bulk.BulkOperation;
import org.opensearch.client.opensearch.core.bulk.BulkResponseItem;
import org.opensearch.client.opensearch.core.bulk.IndexOperation;
import org.opensearch.client.opensearch.core.search.Hit;
import org.opensearch.client.util.ObjectBuilder;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
class PushHistorySearchEngine {

  private static final String INDEX_PREFIX = "push-records";
  private static final String INDEX_DELIM = "-";
  private static final String INDEX_SUFFIX = "000001";

  private static final SortOptions SORT = SortOptions.of(sort -> sort.field(field -> field.field(
      "deliveredAt").order(SortOrder.Desc)));

  private final OpenSearchClient client;

  PushHistorySearchEngine(
      @NonNull final OpenSearchClient openSearchClient) {
    this.client = openSearchClient;
  }

  private static String indexNameOf(final UUID applicationId, final ZonedDateTime deliveredAt) {
    final var utcDate = deliveredAt.withZoneSameInstant(ZoneId.of("UTC"))
        .format(DateTimeFormatter.ofPattern("yyyy-MM"));

    return String.join(INDEX_DELIM, INDEX_PREFIX, applicationId.toString(), utcDate, INDEX_SUFFIX);
  }

  private static String aliasNameOf(final UUID applicationID) {
    return String.join(INDEX_DELIM, INDEX_PREFIX, applicationID.toString());
  }

  private static String idOf(final Long recordId, final Long collectorId, final Long recordSequence) {
    var id = new StringBuilder();
    id = id.append(recordId);
    if (collectorId != null) {
      id = id.append(":").append(collectorId);
    }
    if (recordSequence != null) {
      id = id.append(":").append(recordSequence);;
    }

    return id.toString();
  }

   ErrorCause insert(
      final PushRecordSearchEntity entity) throws IOException {
    final var request = new IndexRequest.Builder<PushRecordSearchEntity>().index(indexNameOf(entity.applicationId(),
            entity.deliveredAt()))
        .id(idOf(entity.recordId(), entity.collectorId(), entity.recordSequence()))
        .document(entity)
        .opType(OpType.Create)
        .routing(entity.deviceId().toString())
        .build();

    try {
      final var response = client.index(request);

      if (response.result() != Result.Created) {
        log.error("Failed to insert history; {}", response);
        throw PushException.of(
            "Inserting push history failed",
            ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR);
      }

      return null;
    } catch (final OpenSearchException e) {
      return e.error();
    }
  }

  List<BulkResponseItem> insertAll(final List<PushRecordSearchEntity> entities)
      throws IOException {
    final var operations = Streams.of(entities)
        .map(entity -> BulkOperation.of(builder -> builder.index(IndexOperation.of(indexBuilder -> indexBuilder.index(
                indexNameOf(entity.applicationId(), entity.deliveredAt()))
            .id(idOf(entity.recordId(), entity.collectorId(), entity.recordSequence()))
            .document(entity)
            .routing(entity.deviceId().toString())))))
        .toList();
    final var request = new BulkRequest.Builder().operations(operations).build();

    final var response = client.bulk(request);

    if (response.errors()) {
      log.error("Failed to insert some histories; {}", response);
    }

    return response.items();
  }

  private static Function<Builder, ObjectBuilder<BoolQuery>> createSearchQuery(
      final String tagQuery,
      final UUID deviceId) {
    return bool -> {
      bool = bool.must(must -> must.match(match -> match.field("deviceId")
          .query(FieldValue.of(deviceId.toString()))));
      if (StringUtils.isBlank(tagQuery)) {
        bool = bool.must(must -> must.queryString(queryString -> queryString.fields("tags")
            .query(tagQuery)));
      }
      return bool;
    };
  }

  List<PushRecordSearchEntity> search(
      final UUID applicationId,
      final UUID deviceId,
      final String tagQuery,
      final Integer page,
      final Integer size) throws IOException {
    final var query = new Query.Builder().bool(createSearchQuery(tagQuery, deviceId)).build();

    final var request = new SearchRequest.Builder().index(aliasNameOf(applicationId))
        .routing(deviceId.toString())
        .query(query)
        .size(size)
        .from(size * page)
        .sort(SORT)
        .build();

    log.info("OpenSearch Query: {}", request.query());

    final var response = client.search(request, PushRecordSearchEntity.class);

    return response.hits().hits().stream().map(Hit::source).toList();
  }

  Long countUnread(final UUID applicationId, final UUID deviceId) throws IOException {
    final var query = new Query.Builder().bool(bool -> bool.must(must -> must.match(match -> match.field(
            "deviceId")
        .query(FieldValue.of(deviceId.toString()))
        .field("read")
        .query(FieldValue.TRUE)))).build();

    final var request = new CountRequest.Builder().index(aliasNameOf(applicationId))
        .routing(deviceId.toString())
        .query(query)
        .build();

    log.info("OpenSearch query: {}", request.query());

    final var response = client.count(request);

    return response.count();
  }

  List<PushRecordHistoryUpdateResultDetailDto> updateAsRead(
      final UUID applicationId,
      final UUID deviceId,
      final Map<Integer, UUID> ids) throws IOException {
    final var updateDocument = PushRecordHistoryUpdateReadDto.builder()
        .read(true)
        .readAt(ZonedDateTime.now())
        .build();

    final var operationBuilder = new BulkOperation.Builder();
    for (final var id : ids.keySet()) {
      operationBuilder.update(update -> update.id(String.valueOf(id))
          .docAsUpsert(false)
          .document(updateDocument));
    }
    final var operation = operationBuilder.build();

    final var request = new BulkRequest.Builder().index(aliasNameOf(applicationId))
        .routing(String.valueOf(deviceId))
        .operations(operation)
        .build();

    final var response = client.bulk(request);
    return response.items()
        .stream()
        .map(item -> tuples(item.id(), StringUtils.equalsIgnoreCase(item.result(), "updated")))
        .map(function((id, updated) -> PushRecordHistoryUpdateResultDetailDto.builder()
            .recordEntryId(ids.get(Integer.parseInt(id)))
            .updated(updated)
            .build()))
        .toList();
  }
}
