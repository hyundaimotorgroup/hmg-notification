package com.hmg.notification.infra.datasource.rdbms.privacy;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SampleUserEntityRepository extends JpaRepository<SampleUserEntity, Long> {
  SampleUserEntity findSampleUserEntityById(long id);
}
