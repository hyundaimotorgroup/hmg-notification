package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordPreEncryptedEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkRecordPreEncryptedEntityRepository extends JpaRepository<KakaotalkRecordPreEncryptedEntity, Integer> {

}