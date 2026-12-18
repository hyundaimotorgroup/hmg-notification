package com.hmg.notification.integration.batch.notification.parameter;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Getter
public class DateTimeJobParameter {

    private ZonedDateTime startTime;
    private ZonedDateTime endTime;

    @Value("#{jobParameters[startTime]}")
    public void setStartTime(String startTime) {
        if (StringUtils.hasText(startTime)) {
            this.startTime = ZonedDateTime.parse(startTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME).withZoneSameInstant(ZoneOffset.UTC).withMinute(0).withSecond(0).withNano(0);
            this.endTime = this.startTime.plusHours(1);
        }
    }
}
