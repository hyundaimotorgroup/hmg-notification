package com.hmg.notification.base.domain.email.record;

import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.infra.datasource.rdbms.privacy.HexStringColumnConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Converts;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "email_records")
@Converts({
    @Convert(converter = HexStringColumnConverter.class, attributeName = "recipientEmail"),
    @Convert(converter = HexStringColumnConverter.class, attributeName = "recipientName"),
    @Convert(converter = HexStringColumnConverter.class, attributeName = "subject"),
    @Convert(converter = HexStringColumnConverter.class, attributeName = "text"),
    @Convert(converter = HexStringColumnConverter.class, attributeName = "html")
})
@AllArgsConstructor
public class EmailRecordPreEncryptedEntity extends EmailRecord {

  public EmailRecordPreEncryptedEntity(EmailRecordEntity recordEntity, EncryptedColumnConverter converter) {
    super(recordEntity.getId(),
        recordEntity.getProductId(),
        recordEntity.getApplicationId(),
        recordEntity.getUniqueKey(),
        recordEntity.getTemplateId(),
        recordEntity.getPayloadId(),
        recordEntity.getTemplateName(),
        recordEntity.getSenderEmail(),
        recordEntity.getSenderName(),
        converter.convertToDatabaseColumnHex(recordEntity.getRecipientEmail()),
        converter.convertToDatabaseColumnHex(recordEntity.getRecipientName()),
        recordEntity.getLocale(),
        converter.convertToDatabaseColumnHex(recordEntity.getSubject()),
        converter.convertToDatabaseColumnHex(recordEntity.getText()),
        converter.convertToDatabaseColumnHex(recordEntity.getHtml()),
        recordEntity.getStatus(),
        recordEntity.getCspResultCode(),
        recordEntity.getDeliveryType(),
        recordEntity.getAwsMessageId(),
        recordEntity.getAttachments(),
        recordEntity.getRequestedAt(),
        recordEntity.getSubmittedAt(),
        recordEntity.getDeliveredAt(),
        recordEntity.getFailedAt(),
        recordEntity.getOpenedAt(),
        recordEntity.getEventType(),
        recordEntity.getPrimaryDeliveryFailedType(),
        recordEntity.getSecondaryDeliveryFailedType(),
        recordEntity.getFailedReason(),
        recordEntity.getAbleToResend(),
        recordEntity.getCreatedAt(),
        recordEntity.getCreatedBy(),
        recordEntity.getUpdatedAt(),
        recordEntity.getUpdatedBy());
  }
}
