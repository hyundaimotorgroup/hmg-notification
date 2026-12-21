package com.hmg.notification.base.domain.rcs.record;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RcsInboundMessageRepository extends JpaRepository<RcsInboundMessageEntity, Long> {

}
