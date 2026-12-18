package com.hmg.notification.base.domain.push.record;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordUniqueKey implements Serializable {

  @Column(name = "entry_id")
  private UUID entryId;

  @Column(name = "collector_id")
  private Long collectorId;

  @Column(name = "record_sequence")
  private Long recordSequence;

}
