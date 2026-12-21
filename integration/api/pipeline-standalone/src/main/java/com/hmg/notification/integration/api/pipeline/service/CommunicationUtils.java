package com.hmg.notification.integration.api.pipeline.service;

import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordEntryDto;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordEntryPageResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordEntryReceiver;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordEntryResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSpecPageResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSpecResponse;
import java.util.Objects;
import org.springframework.data.domain.Slice;

class CommunicationUtils {

  private CommunicationUtils() {
  }

  static PipelineSpecPageResponse toSpecPageResponse(final Slice<PipelineSpecResponse> slice) {
    return PipelineSpecPageResponse.builder()
        .specs(slice.getContent())
        .hasNext(slice.hasNext())
        .hasPrevious(slice.hasPrevious())
        .build();
  }

  static PipelineRecordEntryPageResponse toPageResponse(final Slice<PipelineRecordEntryDto> slice) {
    return PipelineRecordEntryPageResponse.builder()
        .entries(slice.get().map(CommunicationUtils::toEntryResponse).toList())
        .hasNext(slice.hasNext())
        .hasPrevious(slice.hasPrevious())
        .build();
  }

  static PipelineRecordEntryResponse toEntryResponse(final PipelineRecordEntryDto dto) {
    return PipelineRecordEntryResponse.builder()
        .recordId(Objects.toString(dto.id(), null))
        .pipelineId(Objects.toString(dto.pipelineId(), null))
        .pipelineName(dto.pipelineName())
        .billingKey(dto.billingKey())
        .receiver(PipelineRecordEntryReceiver.builder()
            .phoneNumber(dto.receiverNumber())
            .build())
        .status(dto.pipelineRecordStatus())
        .steps(dto.steps().stream()
            .map(PipelineRecordResponse.PipelineStepRecordCommunication::of)
            .toList())
        .createdAt(dto.createdAt())
        .createdBy(dto.createdBy())
        .build();
  }
}