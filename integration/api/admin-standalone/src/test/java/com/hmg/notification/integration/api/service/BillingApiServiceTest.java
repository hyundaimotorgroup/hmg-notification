package com.hmg.notification.integration.api.service;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.domain.admin.billings.model.dto.BillingHistoryDetailDto;
import com.hmg.notification.integration.api.admin.service.BillingApiService;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

public class BillingApiServiceTest {

  private final AdminService adminService;
  private final BillingApiService billingApiService;

  public BillingApiServiceTest() {
    adminService = mock(AdminService.class);
    billingApiService = new BillingApiService(adminService);
  }

  @Test
  public void getBillsExcelTest_Success() throws IOException {
    // given
    var productId = UUID.randomUUID();
    var productId2 = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var productName = "테스트 프로덕트";
    var productName2 = "2 테스트 프로덕트";
    var billingKey = "test-billing-key";
    var billingKey2 = "test-billing-key-2";
    var bills = List.of(
        new BillingHistoryDetailDto(0L, productId, productName, applicationId, billingKey, ApplicationRegion.KR, VendorType.NHN, ApplicationType.SMS, BillingType.SMS, "82", "COUNT", "500", "10", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(1L, productId, productName, applicationId, billingKey, ApplicationRegion.KR, VendorType.NHN, ApplicationType.SMS, BillingType.LMS, "82", "COUNT", "400", "20", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(2L, productId, productName, applicationId, billingKey, ApplicationRegion.EU, VendorType.AWS, ApplicationType.EMAIL, BillingType.COUNT, null, "COUNT", "300", "30", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(3L, productId, productName, applicationId, billingKey, ApplicationRegion.KR, VendorType.NHN, ApplicationType.KAKAOTALK, BillingType.COUNT, null, "COUNT", "200", "40", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(4L, productId, productName, applicationId, billingKey, ApplicationRegion.KR, VendorType.NHN, ApplicationType.PUSH, BillingType.COUNT, null, "COUNT", "100", "50", "USD", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(5L, productId, productName, applicationId, billingKey2, ApplicationRegion.KR, VendorType.NHN, ApplicationType.SMS, BillingType.SMS, "82", "COUNT", "500", "10", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(6L, productId, productName, applicationId, billingKey2, ApplicationRegion.KR, VendorType.NHN, ApplicationType.SMS, BillingType.LMS, "82", "COUNT", "400", "20", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(7L, productId, productName, applicationId, billingKey2, ApplicationRegion.KR, VendorType.AWS, ApplicationType.EMAIL, BillingType.COUNT, null, "COUNT", "300", "30", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(8L, productId, productName, applicationId, billingKey2, ApplicationRegion.KR, VendorType.NHN, ApplicationType.KAKAOTALK, BillingType.COUNT, null, "COUNT", "200", "40", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(9L, productId, productName, applicationId, billingKey2, ApplicationRegion.KR, VendorType.NHN, ApplicationType.PUSH, BillingType.COUNT, null, "COUNT", "100", "50", "USD", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(6L, productId, productName, applicationId, billingKey2, ApplicationRegion.KR, VendorType.NHN, ApplicationType.SMS, BillingType.LMS, "82", "COUNT", "400", "20", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(7L, productId2, productName2, applicationId, billingKey2, ApplicationRegion.NA, VendorType.AWS, ApplicationType.EMAIL, BillingType.COUNT, null, "COUNT", "300", "30", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(8L, productId2, productName2, applicationId, billingKey2, ApplicationRegion.KR, VendorType.NHN, ApplicationType.KAKAOTALK, BillingType.COUNT, null, "COUNT", "200", "40", "KRW", ZonedDateTime.now(), ZonedDateTime.now()),
        new BillingHistoryDetailDto(9L, productId2, productName2, applicationId, billingKey2, ApplicationRegion.KR, VendorType.NHN, ApplicationType.PUSH, BillingType.COUNT, null, "COUNT", "100", "50", "USD", ZonedDateTime.now(), ZonedDateTime.now())
    );

    // when
    doReturn(bills).when(adminService).getBills(eq(2026), eq(1));

    // then
    final var result = billingApiService.getBillsExcel("202601");
    final var file = File.createTempFile("test-billing-history", ".xlsx");
    file.deleteOnExit();
    result.write(new FileOutputStream(file));
  }

}
