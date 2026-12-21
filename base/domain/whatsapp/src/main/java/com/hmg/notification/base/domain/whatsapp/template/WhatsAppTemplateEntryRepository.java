package com.hmg.notification.base.domain.whatsapp.template;

import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplateEntryEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WhatsAppTemplateEntryRepository extends JpaRepository<WhatsAppTemplateEntryEntity, UUID> {

  WhatsAppTemplateEntryEntity findByIdAndProductIdAndApplicationId(UUID id, UUID productId, UUID applicationId);

  WhatsAppTemplateEntryEntity findByProductIdAndApplicationIdAndName(UUID productId, UUID applicationId, String name);

}
