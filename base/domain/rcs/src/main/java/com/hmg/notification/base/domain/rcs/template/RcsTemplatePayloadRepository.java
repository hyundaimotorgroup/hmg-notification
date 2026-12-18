package com.hmg.notification.base.domain.rcs.template;

import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplatePayloadEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RcsTemplatePayloadRepository extends JpaRepository<RcsTemplatePayloadEntity, Long>, RcsTemplatePayloadWithEntryRepository {

  RcsTemplatePayloadEntity findByEntryIdAndArchived(UUID entryId, Boolean archived);

}