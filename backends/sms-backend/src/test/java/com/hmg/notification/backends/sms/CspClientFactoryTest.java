package com.hmg.notification.backends.sms;

import static org.mockito.Mockito.mock;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class CspClientFactoryTest {

  private final CspSmsClientFactory cspClientFactory;
  private final CspSmsClient nhnSmsClient;
  private final CspSmsClient awsSmsClient;

  private static final VendorPayerResult AWS_VENDOR_PAYER = new VendorPayerDetailDto(
      1L,
      "AWS ICT Payer",
      VendorType.AWS,
      List.of(NotificationType.SMS),
      "1234",
      List.of(ApplicationRegion.EU, ApplicationRegion.NA),
      List.of(VendorRegion.DE, VendorRegion.US, VendorRegion.MX));

  public CspClientFactoryTest() {
    this.nhnSmsClient = mock(NhnSmsClient.class);
    this.awsSmsClient = mock(AwsEndUserMessagingClient.class);
    this.cspClientFactory = new CspSmsClientFactory(nhnSmsClient, awsSmsClient);
  }

  @Test
  void test_getClient_byRegion() {
    CspSmsClient krRegionClient = cspClientFactory.getClient(ApplicationRegion.KR, null);
    CspSmsClient naRegionClient = cspClientFactory.getClient(ApplicationRegion.NA, AWS_VENDOR_PAYER);

    Assertions.assertThat(krRegionClient).isEqualTo(nhnSmsClient);
    Assertions.assertThat(naRegionClient).isEqualTo(awsSmsClient);
  }

}