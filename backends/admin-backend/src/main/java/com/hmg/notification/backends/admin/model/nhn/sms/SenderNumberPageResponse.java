package com.hmg.notification.backends.admin.model.nhn.sms;

import java.util.List;

public record SenderNumberPageResponse(
    Integer pageNum,
    Integer pageSize,
    Integer totalCount,
    List<SenderNumberDetailResponse> data) {

}
