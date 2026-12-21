package com.hmg.notification.base.domain.push.template;

import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class PushTemplateEntrySpecs {

  static Specification<PushTemplateEntryEntity> equalApplicationId(UUID applicationId) {
    return (((root, query, criteriaBuilder)
        -> criteriaBuilder.equal(root.get("applicationId"), applicationId)));
  }

  static Specification<PushTemplateEntryEntity> equalTemplateId(UUID templateId) {
    return (((root, query, criteriaBuilder)
        -> criteriaBuilder.equal(root.get("id"), templateId)));
  }

  static Specification<PushTemplateEntryEntity> equalTemplateName(String templateName) {
    return (((root, query, criteriaBuilder)
        -> criteriaBuilder.equal(root.get("name"), templateName)));
  }
}
