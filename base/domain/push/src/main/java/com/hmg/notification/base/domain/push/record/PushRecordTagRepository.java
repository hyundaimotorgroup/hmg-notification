package com.hmg.notification.base.domain.push.record;

import com.hmg.notification.base.domain.push.record.PushRecordTagEntity.Key;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface PushRecordTagRepository extends JpaRepository<PushRecordTagEntity, Key> {

  @Query("SELECT t "
      + "FROM PushRecordTagEntity t "
      + "WHERE t.record.deviceId = :deviceId"
      + " AND t.id.applicationId = :applicationId"
      + " AND t.id.name IN (:tags)")
  List<PushRecordTagEntity> findByDeviceIdAndTagsAndApplicationId(
      UUID deviceId,
      Set<String> tags,
      UUID applicationId,
      PageRequest pageRequest);
}
