package com.hmg.notification.base.domain.send.excel;

import reactor.core.publisher.Flux;

public record ReceiverPage(
    Flux<ExcelReceiver> receiverFlux,
    int page,
    int size,
    long totalCount) {

}
