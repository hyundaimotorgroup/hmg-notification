package com.hmg.notification.base.domain.sms.template.model.dto;

import com.hmg.notification.base.common.dto.sms.model.template.SmsPayloadAttachmentResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import org.springframework.web.multipart.MultipartFile;

@Builder
public record SmsPayloadAttachmentDetailDto(
    UUID productId,
    Integer attachmentId,
    UUID entryId,
    UUID templateId,
    Integer payloadId,
    String location,
    String filename,
    Long size,
    MultipartFile file,
    String cspAttachmentId,
    ZonedDateTime cspAttachedAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements SmsPayloadAttachmentResult {

}
