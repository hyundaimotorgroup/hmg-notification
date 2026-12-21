package com.hmg.notification.base.domain.kakaotalk.template;

import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateButtonEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkTemplateButtonRepository extends
    JpaRepository<KakaotalkTemplateButtonEntity, UUID> {

}
