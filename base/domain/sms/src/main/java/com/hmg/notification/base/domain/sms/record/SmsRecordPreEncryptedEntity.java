package com.hmg.notification.base.domain.sms.record;

import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.infra.datasource.rdbms.privacy.HexStringColumnConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Converts;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Entity
@Table(name = "sms_records")
@Converts({
    @Convert(converter = HexStringColumnConverter.class, attributeName = "recipientNumber"),
    @Convert(converter = HexStringColumnConverter.class, attributeName = "title"),
    @Convert(converter = HexStringColumnConverter.class, attributeName = "body"),
})
@Getter
@AllArgsConstructor
public class SmsRecordPreEncryptedEntity extends SmsRecord {

  public SmsRecordPreEncryptedEntity(SmsRecordEntity recordEntity, EncryptedColumnConverter converter) {
    super(recordEntity.getId(),
        recordEntity.getProductId(),
        recordEntity.getApplicationId(),
        recordEntity.getUniqueKey(),
        recordEntity.getBillingKey(),
        recordEntity.getPayloadId(),
        recordEntity.getTemplateId(),
        recordEntity.getTemplateName(),
        recordEntity.getType(),
        recordEntity.getDeliveryType(),
        recordEntity.getSenderNumber(),
        converter.convertToDatabaseColumnHex(recordEntity.getRecipientNumber()),
        recordEntity.getOptOutNumber(),
        recordEntity.getOptOutType(),
        recordEntity.getCountryCode(),
        converter.convertToDatabaseColumnHex(recordEntity.getTitle()),
        converter.convertToDatabaseColumnHex(recordEntity.getBody()),
        recordEntity.getStatus(),
        recordEntity.getRequestTarget(),
        recordEntity.getRequestId(),
        recordEntity.getRecipientSeq(),
        recordEntity.getRequestId(),
        recordEntity.getRecipientSeq(),
        recordEntity.getRequestedAt(),
        recordEntity.getSubmittedAt(),
        recordEntity.getDeliveredAt(),
        recordEntity.getFailedAt(),
        recordEntity.getResultCode(),
        recordEntity.getResultStatus(),
        recordEntity.getResultCode(),
        recordEntity.getResultStatus(),
        recordEntity.getTotalMessageParts(),
        recordEntity.getTotalMessagePrice(),
        recordEntity.getTotalCarrierFee(),
        recordEntity.getFailedReason(),
        recordEntity.getAbleToResend(),
        recordEntity.getCreatedAt(),
        recordEntity.getCreatedBy(),
        recordEntity.getUpdatedAt(),
        recordEntity.getUpdatedBy());
  }
}
