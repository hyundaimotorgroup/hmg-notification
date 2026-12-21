package com.hmg.notification.base.domain.kakaotalk.template;

import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateEntity;
import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateEntitySimple;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkTemplateRepository extends
    JpaRepository<KakaotalkTemplateEntity, UUID> {

  KakaotalkTemplateEntity findByIdAndProductId(UUID id, UUID productId);

  Page<KakaotalkTemplateEntitySimple> findAllByApplicationIdAndEnabled(
      UUID applicationId,
      Boolean enabled,
      PageRequest pageRequest);

  List<KakaotalkTemplateEntity> findAllByProductIdAndEnabledIsTrue(UUID productId);
}
