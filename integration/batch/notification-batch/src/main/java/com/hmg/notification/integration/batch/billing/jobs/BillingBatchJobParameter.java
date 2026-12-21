package com.hmg.notification.integration.batch.billing.jobs;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.integration.batch.billing.model.enumerate.TimeUnit;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;

@Slf4j
@Getter
public class BillingBatchJobParameter {

  private final LocalDateTime segment;
  private final LocalDateTime datetime;
  private final TimeUnit timeUnit;

  public BillingBatchJobParameter(
      final String datetime,
      final String timeUnit,
      final ApplicationRegion region) {
    this.timeUnit = EnumUtils.getEnumIgnoreCase(TimeUnit.class, timeUnit, TimeUnit.DAILY);

    var _datetime = datetime == null ? LocalDateTime.now().atZone(ZoneId.of("UTC")).toLocalDateTime().minusDays(2) : LocalDateTime.parse(datetime);
    _datetime = _datetime.withMinute(0).withSecond(0).withNano(0);
    if (this.timeUnit == TimeUnit.DAILY) {
      _datetime = _datetime.withHour(0);
    }
    this.segment = _datetime;
    log.info("UTC _datetime: {}", _datetime);
    this.datetime = switch(region) {
      case KR -> _datetime.minusHours(9);
      case EU -> _datetime.minusHours(1);
      case NA -> _datetime.plusHours(8);
    };
    log.info("Local _datetime: {}", this.datetime);
    log.info("Query parameters for this batch");
    log.info("datetimeAsRecordOfLastMonthQueryParam: {}", datetimeAsRecordOfLastMonthQueryParam());
    log.info("datetimeAsSegment: {}", datetimeAsSegment());
    log.info("datetimeAsRecordQueryParam: {}", datetimeAsRecordQueryParam());
    log.info("datetimeNextAsRecordQueryParam: {}", datetimeNextAsRecordQueryParam());
    log.info("datetimeAsSegmentQueryParam: {}", datetimeAsSegmentQueryParam());
  }

  public String datetimeAsRecordOfLastMonthQueryParam() {
    return datetime.minusMonths(1L).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
  }

  public String datetimeAsSegment() {
    if (timeUnit == TimeUnit.HOURLY) {
      return segment.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH"));
    } else {
      return segment.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
  }

  public String datetimeAsRecordQueryParam() {
    return datetime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH"));
  }

  public String datetimeNextAsRecordQueryParam() {
    if (timeUnit == TimeUnit.HOURLY) {
      return datetime.plusHours(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH"));
    } else {
      return datetime.plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH"));
    }
  }

  public String datetimeAsSegmentQueryParam() {
    return datetime.format(DateTimeFormatter.ofPattern("yyyy-MM"));
  }

  public String datetimeForQueryParam() {
    return datetime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }

  public Integer year() {
    return datetime.getYear();
  }

  public Integer month() {
    return datetime.getMonthValue();
  }

}
