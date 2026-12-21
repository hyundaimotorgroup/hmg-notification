package com.hmg.notification.base.domain.sms.record;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SmsRecordPreEncryptedRepository extends JpaRepository<SmsRecordPreEncryptedEntity, Integer> {

}
