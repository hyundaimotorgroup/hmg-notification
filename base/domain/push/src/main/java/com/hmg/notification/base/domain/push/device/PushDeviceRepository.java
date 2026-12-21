package com.hmg.notification.base.domain.push.device;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

interface PushDeviceRepository extends JpaRepository<PushDeviceEntity, UUID> {

  void deleteByDeviceIdAndApplicationId(UUID deviceId, UUID applicationId);

  PushDeviceEntity findByDeviceIdAndApplicationId(UUID deviceId, UUID applicationId);

  PushDeviceEntity findByTokenAndApplicationId(String token, UUID applicationId);

  Slice<PushDeviceEntity> findAllByApplicationId(UUID applicationId, Pageable pageable);

/* language=sql
explain
select pde1_0.id,
       pde1_0.app_version,
       pde1_0.application_id,
       pde1_0.aws_endpoint_arn,
       pde1_0.created_at,
       pde1_0.created_by,
       pde1_0.device_uuid,
       pde1_0.locale,
       pde1_0.model,
       pde1_0.os,
       pde1_0.os_version,
       pde1_0.platform,
       pde1_0.token,
       pde1_0.updated_at,
       pde1_0.updated_by
from push_devices pde1_0
where pde1_0.application_id = 0xCA257933905141FABD8D8700D3069D3B
limit 10;

explain
select pde1_0.id,
       pde1_0.app_version,
       pde1_0.application_id,
       pde1_0.aws_endpoint_arn,
       pde1_0.created_at,
       pde1_0.created_by,
       pde1_0.device_uuid,
       pde1_0.locale,
       pde1_0.model,
       pde1_0.os,
       pde1_0.os_version,
       pde1_0.platform,
       pde1_0.token,
       pde1_0.updated_at,
       pde1_0.updated_by
from push_devices pde1_0
where pde1_0.id = 0x0623CA3BDFFC46F8B3B08BF9531F7AAE
  and pde1_0.application_id = 0xCA257933905141FABD8D8700D3069D3B;
*/
}
