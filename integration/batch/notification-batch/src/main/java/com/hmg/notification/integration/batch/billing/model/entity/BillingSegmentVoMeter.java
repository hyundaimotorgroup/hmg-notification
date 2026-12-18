package com.hmg.notification.integration.batch.billing.model.entity;

import java.math.BigDecimal;

public record BillingSegmentVoMeter(
    String counterUnit,
    BigDecimal counter,
    BigDecimal preCalculatedPrice,
    String countryCode) {

}
