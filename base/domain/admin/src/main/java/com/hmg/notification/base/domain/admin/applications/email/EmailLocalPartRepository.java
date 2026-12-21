package com.hmg.notification.base.domain.admin.applications.email;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailLocalPartRepository extends JpaRepository<EmailLocalPartEntity, UUID> {

  EmailLocalPartEntity findByApplicationIdAndLocalPart(UUID applicationId, String localPart);
}
