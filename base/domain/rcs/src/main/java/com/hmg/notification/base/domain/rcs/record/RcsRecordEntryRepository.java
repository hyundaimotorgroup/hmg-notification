package com.hmg.notification.base.domain.rcs.record;

import com.hmg.notification.base.domain.rcs.record.model.entity.RcsRecordEntryEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface RcsRecordEntryRepository extends JpaRepository<RcsRecordEntryEntity, UUID> {

}