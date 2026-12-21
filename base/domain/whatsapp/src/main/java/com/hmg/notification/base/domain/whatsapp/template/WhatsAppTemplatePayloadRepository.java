package com.hmg.notification.base.domain.whatsapp.template;

import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadEntity;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadEntity.TemplateUniqueKey;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WhatsAppTemplatePayloadRepository extends JpaRepository<WhatsAppTemplatePayloadEntity, UUID>, WhatsAppTemplatePayloadWithEntryRepository {

  WhatsAppTemplatePayloadEntity findByUniqueKeyAndProductIdAndApplicationId(TemplateUniqueKey uniqueKey, UUID productId, UUID applicationId);

  WhatsAppTemplatePayloadEntity findByVendorTemplateId(String vendorTemplateId);

  @Modifying
  @Query("DELETE FROM WhatsAppTemplatePayloadEntity t WHERE t.uniqueKey.id = :id")
  void deleteAllByTemplateId(@Param("id") UUID id);

}
