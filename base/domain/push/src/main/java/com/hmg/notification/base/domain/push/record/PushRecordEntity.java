package com.hmg.notification.base.domain.push.record;

import com.hmg.notification.base.common.dto.push.model.record.ticket.PushRecordTicket;
import com.hmg.notification.base.domain.push.record.PushRecordTagEntity.Key;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.stream.Streams;

@Entity
@Table(name = "push_records")
@SuperBuilder
@AllArgsConstructor
public class PushRecordEntity extends PushRecord {

  public static PushRecordEntity of(final PushRecordTicket ticket) {
    final var entity = PushRecordEntity.builder()
        .id(Optional.ofNullable(ticket.recordId()).map(Long::intValue).orElse(null))
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .uniqueKey(new RecordUniqueKey(
            ticket.entryId(),
            ticket.collectorId(),
            ticket.recordSequence()))

        .methodKey(ticket.method().name())

        .status(ticket.status().name())
        .requestedAt(ticket.requestedAt())
        .submittedAt(ticket.submittedAt())
        .failedAt(ticket.failedAt())
        .failedReason(ticket.failedReason())

        .deviceId(ticket.deviceId())
        .alias(ticket.alias())
        .token(ticket.token())
        .locale(ticket.locale())
        .platform(Optional.ofNullable(ticket.platform()).map(Enum::name).orElse(null))
        .deviceUuid(ticket.deviceUuid())
        .model(ticket.model())
        .os(ticket.os())
        .osVersion(ticket.osVersion())
        .appVersion(ticket.appVersion())

        .templateId(ticket.templateId())
        .payloadId(ticket.payloadId())
        .templateName(ticket.templateName())
        .awsPayload(ticket.payload())

        .awsMessageId(ticket.awsMessageId())
        .createdAt(ticket.recordCreatedAt())
        .createdBy(ticket.recordCreatedBy())
        .updatedAt(ticket.recordUpdatedAt())
        .updatedBy(ticket.recordUpdatedBy())

        .build();

    entity.setTags(Streams.of(ticket.tags())
        .map(tagName -> PushRecordTagEntity.builder()
            .id(Key.builder().applicationId(ticket.applicationId()).name(tagName).build())
            .record(entity)
            .build())
        .collect(Collectors.toSet()));

    return entity;
  }
}
