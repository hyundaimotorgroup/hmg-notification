package com.hmg.notification.integration.api.admin.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingHistory;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.apache.commons.lang3.stream.Streams;

public record GroupedBillingHistory(
    int size, List<ProductBillingHistory> productBillingHistories) {

  public static GroupedBillingHistory of(List<? extends BillingHistory> bills) {
    final var mappedBills = Streams.of(bills).collect(
        Collectors.groupingBy(bill -> new ProductIdentity(bill.productId(), bill.productName())));
    final var list = new ArrayList<ProductBillingHistory>();
    for (final var entry : mappedBills.entrySet()) {
      list.add(ProductBillingHistory.of(
          entry.getKey().productId(), entry.getKey().productName(),
          entry.getValue()));
    }
    return new GroupedBillingHistory(list.size(), list);
  }

  private record ProductIdentity(UUID productId, String productName) {

  }

  public record ProductBillingHistory(
      UUID productId,
      String productName,
      int size,
      List<RegionBillingHistory> regionBillingHistories) {

    private static ProductBillingHistory of(
        final UUID productId,
        final String productName,
        final List<? extends BillingHistory> bills) {
      final var mappedBills = Streams.of(bills)
          .collect(Collectors.groupingBy(BillingHistory::region));
      final var list = new ArrayList<RegionBillingHistory>();
      for (final var entry : mappedBills.entrySet()) {
        list.add(RegionBillingHistory.of(entry.getKey(), entry.getValue()));
      }

      return new ProductBillingHistory(productId, productName, bills.size(), list);
    }
  }

  public record RegionBillingHistory(
      ApplicationRegion region,
      int size,
      List<BillingKeyBillingHistory> billingKeyBillingHistories) {

    private static RegionBillingHistory of(final  ApplicationRegion region, List<? extends BillingHistory> bills) {
      final var mappedBills = Streams.of(bills)
          .collect(Collectors.groupingBy(BillingHistory::billingKey));
      final var list = new ArrayList<BillingKeyBillingHistory>();
      for (final var entry : mappedBills.entrySet()) {
        list.add(BillingKeyBillingHistory.of(entry.getKey(), entry.getValue()));
      }
      return new RegionBillingHistory(region, bills.size(), list);
    }
  }

  public record BillingKeyBillingHistory(
      String billingKey,
      int size,
      List<ApplicationTypeBillingHistory> applicationTypeBillingHistories) {

    private static BillingKeyBillingHistory of(
        final String billingKey,
        List<? extends BillingHistory> bills) {
      final var mappedBills = Streams.of(bills)
          .collect(Collectors.groupingBy(BillingHistory::applicationType));
      final var list = new ArrayList<ApplicationTypeBillingHistory>();
      for (final var entry : mappedBills.entrySet()) {
        list.add(ApplicationTypeBillingHistory.of(entry.getKey(), entry.getValue()));
      }

      return new BillingKeyBillingHistory(billingKey, bills.size(), list);
    }
  }

  public record ApplicationTypeBillingHistory(
      ApplicationType applicationType, int size, List<? extends BillingHistory> bills) {

    private static ApplicationTypeBillingHistory of(
        final ApplicationType applicationType,
        final List<? extends BillingHistory> bills) {
      return new ApplicationTypeBillingHistory(applicationType, bills.size(), bills);
    }
  }
}
