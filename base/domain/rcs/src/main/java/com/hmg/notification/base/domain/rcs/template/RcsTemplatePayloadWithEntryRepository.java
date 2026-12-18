package com.hmg.notification.base.domain.rcs.template;

import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplatePayloadEntity;

import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface RcsTemplatePayloadWithEntryRepository {

  Slice<RcsTemplatePayloadEntity> findAll(
      Specification<RcsTemplatePayloadEntity> spec,
      Set<String> sectors,
      Pageable pageable);

  long countAll(
      Specification<RcsTemplatePayloadEntity> spec,
      Set<String> sectors);
}