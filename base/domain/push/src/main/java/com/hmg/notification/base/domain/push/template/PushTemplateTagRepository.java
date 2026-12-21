package com.hmg.notification.base.domain.push.template;

import com.hmg.notification.base.domain.push.template.PushTemplateTagEntity.Key;
import java.util.Collection;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PushTemplateTagRepository extends JpaRepository<PushTemplateTagEntity, Key> {

  void deleteAllByEntryIdIn(Collection<UUID> entryIds);
}
