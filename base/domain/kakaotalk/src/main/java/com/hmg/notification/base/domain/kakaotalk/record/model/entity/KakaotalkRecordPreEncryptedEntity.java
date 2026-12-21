package com.hmg.notification.base.domain.kakaotalk.record.model.entity;

import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.infra.datasource.rdbms.privacy.HexStringColumnConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Converts;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "kakaotalk_records")
@Converts({
    @Convert(converter = HexStringColumnConverter.class, attributeName = "receiverNumber"),
    @Convert(converter = HexStringColumnConverter.class, attributeName = "content")
})
@SuperBuilder
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class KakaotalkRecordPreEncryptedEntity extends KakaotalkRecord {

  public KakaotalkRecordPreEncryptedEntity(KakaotalkRecordEntity recordEntity, EncryptedColumnConverter converter) {
    super(
        recordEntity.id,
        recordEntity.applicationId,
        recordEntity.productId,
        recordEntity.uniqueKey,
        recordEntity.templateId,
        recordEntity.templateName,
        recordEntity.senderKey,
        converter.convertToDatabaseColumnHex(recordEntity.receiverNumber),
        recordEntity.billingKey,
        recordEntity.templateCode,
        recordEntity.channelId,
        converter.convertToDatabaseColumnHex(recordEntity.content),
        recordEntity.imageUrl,
        recordEntity.messageType,
        recordEntity.emphasizeType,
        recordEntity.securityFlag,
        recordEntity.categoryCode,
        recordEntity.buttons,
        recordEntity.representLink,
        recordEntity.status,
        recordEntity.requestedAt,
        recordEntity.submittedAt,
        recordEntity.deliveredAt,
        recordEntity.failedAt,
        recordEntity.failedReason,
        recordEntity.requestId,
        recordEntity.recipientSeq,
        recordEntity.cspResultCode,
        recordEntity.createdAt,
        recordEntity.createdBy,
        recordEntity.updatedAt,
        recordEntity.updatedBy
    );
  }
}
