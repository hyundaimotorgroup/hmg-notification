package com.hmg.notification.base.domain.push.device;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface PushMappingRepository extends JpaRepository<PushMappingEntity, Long> {

  @Query("SELECT m " +
      "FROM PushMappingEntity m " +
      "WHERE m.alias.name = :alias " +
      "AND m.applicationId = :applicationId " +
      "AND m.alias.applicationId = :applicationId " +
      "AND m.device.applicationId = :applicationId")
  List<PushMappingEntity> findByApplicationIdAndAlias(UUID applicationId, String alias);

  @Query("""
    SELECT m
    FROM PushMappingEntity m
    JOIN FETCH m.device d
    WHERE m.applicationId = :applicationId and m.alias.aliasId = :aliasId
  """)
  Slice<PushMappingEntity> findByApplicationIdAndAliasId(UUID applicationId, Integer aliasId, Pageable pageable);

  @Query("SELECT m " +
      "FROM PushMappingEntity m " +
      "WHERE m.device.deviceId = :deviceId " +
      "AND m.applicationId = :applicationId " +
      "AND m.alias.applicationId = :applicationId " +
      "AND m.device.applicationId = :applicationId")
  List<PushMappingEntity> findByApplicationIdAndDeviceId(UUID applicationId, UUID deviceId);

  @Query("""
      SELECT m
            FROM PushMappingEntity m
            LEFT JOIN FETCH m.alias a
      WHERE m.applicationId = :applicationId
      AND m.device.deviceId IN (:deviceIds)
      """)
  List<PushMappingEntity> findByApplicationIdAndDeviceIdIn(UUID applicationId, List<UUID> deviceIds);

  @Query("SELECT m " +
      "FROM PushMappingEntity m " +
      "WHERE m.device.deviceId = :deviceId " +
      "AND m.applicationId = :applicationId " +
      "AND m.alias.applicationId = :applicationId " +
      "AND m.device.applicationId = :applicationId")
  List<PushMappingEntity> findByApplicationIdAndDeviceIdAndAlias(UUID applicationId, UUID deviceId);

  Boolean existsByApplicationIdAndAliasAndDevice(UUID applicationId, PushAliasEntity alias, PushDeviceEntity device);

/*
explain
select pme1_0.id,
       pme1_0.alias_id,
       pme1_0.application_id,
       pme1_0.created_at,
       pme1_0.created_by,
       pme1_0.device_id,
       d1_0.id,
       d1_0.app_version,
       d1_0.application_id,
       d1_0.aws_endpoint_arn,
       d1_0.created_at,
       d1_0.created_by,
       d1_0.device_uuid,
       d1_0.locale,
       d1_0.model,
       d1_0.os,
       d1_0.os_version,
       d1_0.platform,
       d1_0.token,
       d1_0.updated_at,
       d1_0.updated_by,
       pme1_0.product_id
from push_mappings pme1_0
         join push_devices d1_0 on d1_0.id = pme1_0.device_id
where pme1_0.application_id = 0xCA257933905141FABD8D8700D3069D3B
  and pme1_0.alias_id = 4982
limit 10;

explain
select pme1_0.id,
       pme1_0.alias_id,
       a1_0.id,
       a1_0.application_id,
       a1_0.created_at,
       a1_0.created_by,
       a1_0.name,
       a1_0.product_id,
       pme1_0.application_id,
       pme1_0.created_at,
       pme1_0.created_by,
       pme1_0.device_id,
       pme1_0.product_id
from push_mappings pme1_0
         left join push_aliases a1_0 on a1_0.id = pme1_0.alias_id
where pme1_0.application_id = 0xCA257933905141FABD8D8700D3069D3B
  and pme1_0.device_id in (0x0623CA3BDFFC46F8B3B08BF9531F7AAE, 0xA4DA6E559AE24F39951BB2039971EF68);
*/
}
