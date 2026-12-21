package com.hmg.notification.integration.api.admin.service;

import static com.hmg.notification.integration.api.admin.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingHistory;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.product.model.dto.SafeSearchByBillingKeyDto;
import com.hmg.notification.base.domain.admin.product.model.dto.SafeSearchByBillingKeyPlatformDto;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingHistoryResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeyPlatformSearchRequest;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeyResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeySearchRequest;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeysPlatformResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeysResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.DeleteBillingKeyRequest;
import com.hmg.notification.integration.api.admin.model.communication.billing.RegisterBillingKeyRequest;
import com.hmg.notification.integration.api.admin.model.dto.GroupedBillingHistory;
import com.hmg.notification.integration.api.admin.model.enumerate.BillingHistorySearchType;
import io.micrometer.common.util.StringUtils;
import java.io.IOException;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BillingApiService {

  private static final int LIMIT_SEARCH_MONTH = 6;

  private final AdminService adminService;

  public BillingApiService(@NonNull final AdminService adminService) {
    this.adminService = adminService;
  }

  public BillingKeyResponse registerBillingKeys(
      final UUID productId,
      final RegisterBillingKeyRequest request) {

    final var response = adminService.registerBillingKeys(
        productId, request.billingKey(),
        request.description());

    return toResponse(response);
  }

  public void deleteBillingKeys(
      final UUID productId,
      final DeleteBillingKeyRequest body) {
    var billingKeys = body.billingKeys().stream()
        .map(UUID::fromString)
        .toList();

    adminService.deleteBillingKeys(productId, billingKeys);
  }

  public BillingKeysResponse getBillingKeys(
      final UUID productId,
      final BillingKeySearchRequest searchRequest) {
    final var pageRequest = PageRequest.of(
        searchRequest.page(), searchRequest.size(), Sort.by(Sort.Order.desc("createdAt")));

    final var safeSearch = SafeSearchByBillingKeyDto.builder()
        .productId(productId)
        .deleted(searchRequest.deleted())
        .billingKey(searchRequest.billingKey())
        .pageRequest(pageRequest)
        .build();

    final var billingKeys = adminService.getBillingKeys(safeSearch);

    return BillingKeysResponse.builder()
        .hasNext(billingKeys.hasNext())
        .hasPrevious(billingKeys.hasPrevious())
        .billingKeys(billingKeys.map(CommunicationUtils::toResponse).toList())
        .build();
  }

  public BillingKeysPlatformResponse getBillingKeysPlatform(
      final BillingKeyPlatformSearchRequest searchRequest) {
    final var now = YearMonth.now();
    final var beforeYearMonth = now.minusMonths(LIMIT_SEARCH_MONTH);
    final var target = YearMonth.from(searchRequest.fromDate());

    if (target.isAfter(now) || target.isBefore(beforeYearMonth)) {
      log.error("Billing key can't search before 6 month");
      throw AdminException.of(
          "Billing key can't search before 6 month",
          ErrorType.BILLING_KEY_CREATING_ERROR);
    }

    final var from = searchRequest.fromDate()
        .withDayOfMonth(1)
        .withHour(0)
        .withMinute(0)
        .withSecond(0)
        .withNano(0);
    final var to = searchRequest.fromDate()
        .with(TemporalAdjusters.lastDayOfMonth())
        .withHour(23)
        .withMinute(59)
        .withSecond(59)
        .withNano(999_999_999);

    final var pageRequest = PageRequest.of(
        searchRequest.page(), searchRequest.size(), Sort.by(Sort.Order.desc("product_id")));

    final var safeSearch = SafeSearchByBillingKeyPlatformDto.builder()
        .productId(StringUtils.isNotBlank(searchRequest.productId()) ? UUID.fromString(
            searchRequest.productId()) : null)
        .from(from)
        .to(to)
        .pageRequest(pageRequest)
        .build();

    final var billingKeys = adminService.getBillingKeysPlatform(safeSearch);

    return BillingKeysPlatformResponse.builder()
        .hasNext(billingKeys.hasNext())
        .hasPrevious(billingKeys.hasPrevious())
        .billingKeys(billingKeys.map(CommunicationUtils::toResponse).toList())
        .build();
  }

  public BillingHistoryResponse getBills(
      final BillingHistorySearchType kind,
      final String value,
      final String yearmonth) {
    final var year = Integer.parseInt(yearmonth.substring(0, 4));
    final var month = Integer.parseInt(yearmonth.substring(4, 6));
    final var result = switch (value == null ? null : kind) {
      case ALL -> adminService.getBills(year, month);
      case PRODUCT_ID -> adminService.getBillsByProductId(UUID.fromString(value), year, month);
      case PRODUCT_NAME -> adminService.getBillsByProductName(value, year, month);
      case BILLING_KEY -> adminService.getBillsByBillingKey(value, year, month);
      case null -> adminService.getBills(year, month);
    };

    return BillingHistoryResponse.of(yearmonth, result);
  }

  public BillingHistoryResponse getBills(
      final UUID productId,
      final String yearmonth) {
    final var year = Integer.parseInt(yearmonth.substring(0, 4));
    final var month = Integer.parseInt(yearmonth.substring(4, 6));
    final var result = adminService.getBillsByProductId(productId, year, month);

    return BillingHistoryResponse.of(yearmonth, result);
  }

  public XSSFWorkbook getBillsExcel(final String yearmonth) throws IOException {
    final var year = Integer.parseInt(yearmonth.substring(0, 4));
    final var month = Integer.parseInt(yearmonth.substring(4, 6));
    final var bills = adminService.getBills(year, month);

    final var xssfWorkbook = new XSSFWorkbook();

    final var wrapTextStyle = xssfWorkbook.createCellStyle();
    wrapTextStyle.setWrapText(true);

    final var sheet = xssfWorkbook.createSheet();
    initializeSheet(sheet, yearmonth, "1500", bills);
    fillExcelContents(sheet, bills);
    sheet.setArbitraryExtraWidth(1000);
    for (int i = 0; i < 12; i++) {
      sheet.autoSizeColumn(i, true);
    }
    return xssfWorkbook;
  }

  private static void initializeSheet(
      final XSSFSheet sheet,
      final String yearmonth,
      final String exchangeRate,
      final List<? extends BillingHistory> bills) {
    final var titleRow = sheet.createRow(0);
    titleRow.createCell(0).setCellValue("Target: " + yearmonth);
    titleRow.createCell(1).setCellValue("Exchange Rate:");
    titleRow.createCell(2).setCellValue(Double.parseDouble(exchangeRate));

    final var headerRow = sheet.createRow(1);
    headerRow.createCell(0).setCellValue("Product ID");
    headerRow.createCell(1).setCellValue("Product 이름");
    headerRow.createCell(2).setCellValue("리전");
    headerRow.createCell(3).setCellValue("빌링 키");
    headerRow.createCell(4).setCellValue("발송 유형");
    headerRow.createCell(5).setCellValue("타입");
    headerRow.createCell(6).setCellValue("카운터 유형");
    headerRow.createCell(7).setCellValue("카운터 값");
    headerRow.createCell(8).setCellValue("단위 비용");
    headerRow.createCell(9).setCellValue("청구 비용");
    headerRow.createCell(10).setCellValue("통화");
    headerRow.createCell(11).setCellValue("청구 비용(한화)");

    var rowIndex = 2;
    for (final var bill : bills) {
      final var row = sheet.createRow(rowIndex++);
      for (int colIndex = 0; colIndex < 12; colIndex++) {
        row.createCell(colIndex);
      }
    }
  }

  private static void fillExcelContents(
      final XSSFSheet sheet,
      final List<? extends BillingHistory> bills) {
    final var groupedBillingHistory = GroupedBillingHistory.of(bills);
    final var productBills = groupedBillingHistory.productBillingHistories();
    var rowIndex = 2;
    XSSFCell cell;
    for (final var productBill : productBills) {
      if (productBill.size() > 1) {
        sheet.addMergedRegion(
            new CellRangeAddress(rowIndex, rowIndex + productBill.size() - 1, 0, 0));
        sheet.addMergedRegion(
            new CellRangeAddress(rowIndex, rowIndex + productBill.size() - 1, 1, 1));
      }
      cell = sheet.getRow(rowIndex).getCell(0);
      cell.setCellValue(productBill.productId().toString());
      cell = sheet.getRow(rowIndex).getCell(1);
      cell.setCellValue(productBill.productName());

      for (final var regionBill : productBill.regionBillingHistories()) {
        if (regionBill.size() > 1) {
          sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex + regionBill.size() - 1, 2, 2));
        }
        cell = sheet.getRow(rowIndex).getCell(2);
        cell.setCellValue(regionBill.region().name());

        for (final var billingKeyBill : regionBill.billingKeyBillingHistories()) {
          if (billingKeyBill.size() > 1) {
            sheet.addMergedRegion(
                new CellRangeAddress(rowIndex, rowIndex + billingKeyBill.size() - 1, 3, 3));
          }
          cell = sheet.getRow(rowIndex).getCell(3);
          cell.setCellValue(billingKeyBill.billingKey());

          for (final var applicationTypeBill : billingKeyBill.applicationTypeBillingHistories()) {
            if (applicationTypeBill.size() > 1) {
              sheet.addMergedRegion(
                  new CellRangeAddress(rowIndex, rowIndex + applicationTypeBill.size() - 1, 4, 4));
            }
            cell = sheet.getRow(rowIndex).getCell(4);
            cell.setCellValue(applicationTypeBill.applicationType().toString());

            for (final var bill : applicationTypeBill.bills()) {
              final var row = sheet.getRow(rowIndex++);
              row.getCell(5).setCellValue(bill.billingType().toString());
              row.getCell(6).setCellValue(bill.counterUnit());
              row.getCell(7).setCellValue(Double.parseDouble(bill.counter()));
              row.getCell(8).setCellValue(Double.parseDouble(bill.price()));
              row.getCell(9).setCellFormula("H" + rowIndex + "*I" + rowIndex);
              row.getCell(10).setCellValue(bill.currency());
              if ("USD".equals(bill.currency())) {
                row.getCell(11).setCellFormula("C1*J" + rowIndex);
              } else {
                row.getCell(11).setCellFormula("J" + rowIndex);
              }
            }
          }
        }
      }
    }
  }
}
