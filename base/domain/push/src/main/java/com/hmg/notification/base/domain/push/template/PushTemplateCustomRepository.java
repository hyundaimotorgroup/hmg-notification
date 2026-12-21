package com.hmg.notification.base.domain.push.template;

import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface PushTemplateCustomRepository {

  Slice<UUID> findIdsWithLocaleAndEnabledTrue(
      Specification<PushTemplateEntryEntity> specs,
      String locale,
      Set<String> sectors,
      Pageable pageable);
}
