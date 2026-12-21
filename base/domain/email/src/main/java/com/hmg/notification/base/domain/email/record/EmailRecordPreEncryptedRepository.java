package com.hmg.notification.base.domain.email.record;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailRecordPreEncryptedRepository extends JpaRepository<EmailRecordPreEncryptedEntity, Integer> {

}
