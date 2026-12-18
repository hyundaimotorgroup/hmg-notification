package com.hmg.notification.backends.sms.model.nhn;

import com.hmg.notification.backends.sms.model.dto.SmsOptOutedNumberDetailDto;
import java.util.List;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

public record OptOutedNumberPageResponse(
    Integer pageNum,
    Integer pageSize,
    Integer totalCount,
    List<OptOutedNumberResponse> data) {

  public static Slice<SmsOptOutedNumberDetailDto> toDetailDto(final OptOutedNumberPageResponse response) {
    return new SliceImpl<>(
        Streams.of(response.data).map(OptOutedNumberResponse::toDetailDto).toList(),
        PageRequest.of(response.pageNum, response.pageSize),
        response.totalCount > (response.pageNum + 1) * response.pageSize);
  }

}
