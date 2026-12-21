package com.hmg.notification.backends.email.model.vo;

import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import java.util.List;
import lombok.Builder;
import org.springframework.web.multipart.MultipartFile;

@Builder
public record SendEmailWithContentsAndAttachmentsRequest(
    String fromArn,
    String configurationSet,
    String messageId,
    String fromEmail,
    String fromName,
    String toEmail,
    String toName,
    String subject,
    String html,
    String text,
    EmailDeliveryType deliveryType,
    List<SendEmailAttachment> payloadAttachments,
    List<SendEmailContent> payloadContents,
    List<? extends MultipartFile> personalContents,
    List<? extends MultipartFile> personalAttachments) {

}
