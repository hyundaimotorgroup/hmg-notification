package com.hmg.notification.base.domain.sms.template;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmsTemplatePayloadRepository
    extends JpaRepository<SmsTemplatePayloadEntity, Integer> {

  SmsTemplatePayloadEntity findByEntryIdAndProductIdAndArchived(
      UUID entryId, UUID productId, Boolean archived);

  List<SmsTemplatePayloadEntity> findByEntryIdInAndProductIdAndArchived(
      List<UUID> entryIds, UUID productId, Boolean archived);

  Boolean existsByProductIdAndDeliveryTypeAndArchivedIsFalse(UUID productId, SmsDeliveryType deliveryType);

  Boolean existsByProductIdAndDeliveryTypeAndOptOutSetting_IdAndArchivedIsFalse(UUID productId, SmsDeliveryType deliveryType, Long optOutSettingId);

}
