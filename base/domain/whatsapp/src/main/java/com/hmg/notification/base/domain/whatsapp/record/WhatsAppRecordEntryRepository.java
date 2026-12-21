package com.hmg.notification.base.domain.whatsapp.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface WhatsAppRecordEntryRepository extends
    JpaRepository<WhatsAppRecordEntryEntity, UUID> {

  WhatsAppRecordEntryEntity findByIdAndCreatedAtAfter(UUID id, ZonedDateTime createdAt);

}
