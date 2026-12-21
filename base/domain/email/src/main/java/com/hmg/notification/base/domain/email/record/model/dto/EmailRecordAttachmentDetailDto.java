package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.email.model.record.EmailRecordAttachmentResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordAttachmentDetailDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    UUID templateId,
    Integer payloadId,
    Integer recordId,
    Integer attachmentId,
    Boolean content,
    String filename,
    String location,
    Long size,
    ZonedDateTime createdAt,
    String createdBy)
    implements EmailRecordAttachmentResult {

}
