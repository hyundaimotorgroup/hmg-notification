package com.hmg.notification.integration.api.sms.model.communication.template;

import com.hmg.notification.integration.api.sms.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.advertisement.AdvertisementOptOutSettingResponse;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record TemplateResponse(
    String templateId,
    String name,
    String description,
    String title,
    String body,
    String type,
    List<AttachmentWithIdResponse> attachments,
    String deliveryType,
    AdvertisementOptOutSettingResponse optOutSetting,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
