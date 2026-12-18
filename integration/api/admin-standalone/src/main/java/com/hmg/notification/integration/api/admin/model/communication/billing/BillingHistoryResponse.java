package com.hmg.notification.integration.api.admin.model.communication.billing;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingHistory;
import com.hmg.notification.base.common.dto.admin.model.product.Product;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.apache.commons.lang3.stream.Streams;

public record BillingHistoryResponse(
    String month,
    Map<String, String> exchanges,
    List<Bill> bills) {

  record Bill(
      UUID productId,
      String productName,
      ApplicationRegion region,
      ApplicationType applicationType,
      String billingKey,
      BillingType billingType,
      VendorType vendor,
      String counter,
      String counterUnit,
      String price,
      String currency) {

    public static Bill of(final BillingHistory result) {
      return new Bill(
          result.productId(),
          result.productName(),
          result.region(),
          result.applicationType(),
          result.billingKey(),
          result.billingType(),
          result.vendor(),
          result.counter(),
          result.counterUnit(),
          result.price(),
          result.currency());
    }

    private static Bill add(
        final Bill left,
        final Bill right) {
      return new Bill(
          left.productId,
          left.productName,
          left.region,
          left.applicationType,
          left.billingKey,
          left.billingType,
          left.vendor,
          new BigDecimal(left.counter).add(new BigDecimal(right.counter)).toString(),
          left.counterUnit,
          left.price,
          left.currency());
    }
  }

  public static BillingHistoryResponse of(
      final String month,
      final List<? extends BillingHistory> results) {
    return new BillingHistoryResponse(
        month,
        Map.of(
            "USD",
            "1500"),
        Streams.of(results)
            .map(Bill::of)
            .collect(Collectors.groupingBy(BillKey::of))
            .values()
            .stream()
            .flatMap(groupBills -> groupBills.stream()
                .reduce(Bill::add)
                .stream())
            .sorted(Comparator.comparing(v -> BillKey.of(v).toString()))
            .toList());
  }

  private record BillKey(
      UUID productId,
      ApplicationRegion region,
      ApplicationType applicationType,
      String billingKey,
      BillingType billingType) {

    private static BillKey of(final Bill bill) {
      return new BillKey(
          bill.productId,
          bill.region,
          bill.applicationType,
          bill.billingKey,
          bill.billingType);
    }
  }

}
