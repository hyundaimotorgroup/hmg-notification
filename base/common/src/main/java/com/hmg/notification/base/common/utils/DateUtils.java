package com.hmg.notification.base.common.utils;

import io.micrometer.common.util.StringUtils;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalUnit;

public final class DateUtils {

  private DateUtils() {}

  /*
    * @return
   */
  public static DateFromTo getDefaultDateRange(String from,
      String to, Long amount, TemporalUnit unit) {
    if (!StringUtils.isBlank(from) && !StringUtils.isBlank(to))
      return new DateFromTo(ZonedDateTime.parse(from), ZonedDateTime.parse(to));

    if (!StringUtils.isBlank(from) && StringUtils.isBlank(to)) {
      var inferredFrom = ZonedDateTime.parse(from);
      return new DateFromTo(inferredFrom, inferredFrom.plus(amount, unit));
    }

    if (StringUtils.isBlank(from) && !StringUtils.isBlank(to)) {
      var inferredTo = ZonedDateTime.parse(to);
      return new DateFromTo(inferredTo.minus(amount, unit), inferredTo);
    }

    var now = ZonedDateTime.now();
    return new DateFromTo(now.minus(amount, unit), now);
  }
}
