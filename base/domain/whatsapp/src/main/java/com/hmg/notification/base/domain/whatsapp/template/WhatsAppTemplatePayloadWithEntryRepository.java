package com.hmg.notification.base.domain.whatsapp.template;

import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadWithEntryEntity;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface WhatsAppTemplatePayloadWithEntryRepository {

  Slice<WhatsAppTemplatePayloadWithEntryEntity> findAll(Specification<WhatsAppTemplatePayloadWithEntryEntity> spec, Set<String> sectors, Pageable pageable);

  long countAll(Specification<WhatsAppTemplatePayloadWithEntryEntity> spec, Set<String> sectors);

}
