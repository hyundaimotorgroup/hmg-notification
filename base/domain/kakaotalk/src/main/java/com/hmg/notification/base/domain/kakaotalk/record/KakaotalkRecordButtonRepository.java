package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordButtonEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkRecordButtonRepository extends
    JpaRepository<KakaotalkRecordButtonEntity, UUID> {

}
