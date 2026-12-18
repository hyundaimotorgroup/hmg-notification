package com.hmg.notification.base.domain.email.template.model.dto;

import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachmentResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import org.springframework.web.multipart.MultipartFile;

@Builder
public record EmailPayloadAttachmentDetailDto(
    UUID productId,
    Integer attachmentId,
    UUID entryId,
    UUID templateId,
    Integer payloadId,
    Boolean content,
    String location,
    String filename,
    Long size,
    MultipartFile file,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements EmailPayloadAttachmentResult {

}
