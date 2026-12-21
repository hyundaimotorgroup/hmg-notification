package com.hmg.notification.base.domain.sms.record;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordUniqueKey implements Serializable {

  @Column(name = "entry_id")
  private UUID entryId;

  @Column(name = "collector_id")
  private Long collectorId;

  @Column(name = "record_sequence")
  private Long recordSequence;
}