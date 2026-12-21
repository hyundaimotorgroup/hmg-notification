package com.hmg.notification.integration.batch.billing.model.entity;

import java.math.BigDecimal;

public record UnitPriceVo(
    BigDecimal price,
    String currency) {

}
