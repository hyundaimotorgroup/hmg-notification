package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordRepresentLinkEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkRecordRepresentLinkRepository extends
    JpaRepository<KakaotalkRecordRepresentLinkEntity, UUID> {

}
