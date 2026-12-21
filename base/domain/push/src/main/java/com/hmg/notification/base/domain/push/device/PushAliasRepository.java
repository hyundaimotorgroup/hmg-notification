package com.hmg.notification.base.domain.push.device;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PushAliasRepository extends JpaRepository<PushAliasEntity, Long> {

  PushAliasEntity findByApplicationIdAndName(UUID applicationId, String alias);

/*
explain
select pae1_0.id,
       pae1_0.application_id,
       pae1_0.created_at,
       pae1_0.created_by,
       pae1_0.name,
       pae1_0.product_id
from push_aliases pae1_0
where pae1_0.application_id = 'CA257933905141FABD8D8700D3069D3B'
  and pae1_0.name = 'foo:jhkim';
*/
}
