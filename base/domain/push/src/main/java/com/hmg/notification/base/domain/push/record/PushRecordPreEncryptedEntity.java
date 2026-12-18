package com.hmg.notification.base.domain.push.record;

import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "push_records")
//@Converts({
//    @Convert(converter = HexStringColumnConverter.class, attributeName = "awsPayload")
//})
@AllArgsConstructor
public class PushRecordPreEncryptedEntity extends PushRecord {

  public PushRecordPreEncryptedEntity(PushRecordEntity entity, EncryptedColumnConverter converter) {
    super(
        entity.getId(),
        entity.getAwsMessageId(),
        entity.getAwsPayload(),
        entity.getUniqueKey(),
        entity.getProductId(),
        entity.getApplicationId(),
        entity.getDeviceId(),
        entity.getTemplateId(),
        entity.getPayloadId(),
        entity.getTemplateName(),
        entity.getAlias(),
        entity.getToken(),
        entity.getMethodKey(),
        entity.getDeviceUuid(),
        entity.getPlatform(),
        entity.getLocale(),
        entity.getModel(),
        entity.getOs(),
        entity.getOsVersion(),
        entity.getAppVersion(),
        entity.getStatus(),
        entity.getRequestedAt(),
        entity.getSubmittedAt(),
        entity.getDeliveredAt(),
        entity.getReadAt(),
        entity.getClickedAt(),
        entity.getFailedAt(),
        entity.getFailedReason(),
        entity.getAbleToResend(),
        entity.getTags(),
        entity.getCreatedAt(),
        entity.getCreatedBy(),
        entity.getUpdatedAt(),
        entity.getUpdatedBy()
    );
  }
}
