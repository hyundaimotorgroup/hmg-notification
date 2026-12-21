package com.hmg.notification.base.domain.kakaotalk.template;

import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateRepresentLinkEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkTemplateRepresentLinkRepository extends
    JpaRepository<KakaotalkTemplateRepresentLinkEntity, UUID> {

}
