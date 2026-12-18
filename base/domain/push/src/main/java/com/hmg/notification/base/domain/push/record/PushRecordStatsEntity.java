package com.hmg.notification.base.domain.push.record;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PushRecordStatsEntity {

  String status;
  Long count;

}
