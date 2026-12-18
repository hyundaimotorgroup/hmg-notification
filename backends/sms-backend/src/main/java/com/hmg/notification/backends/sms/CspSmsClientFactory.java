package com.hmg.notification.backends.sms;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CspSmsClientFactory {

  private final CspSmsClient nhnSmsClient;
  private final CspSmsClient awsSmsClient;

  public CspSmsClientFactory(
      @Qualifier("nhnSmsClient") CspSmsClient nhnSmsClient,
      @Qualifier("awsSmsClient") CspSmsClient awsSmsClient) {
    this.nhnSmsClient = nhnSmsClient;
    this.awsSmsClient = awsSmsClient;
  }

  public CspSmsClient getClient(final ApplicationRegion applicationRegion, final VendorPayer vendorPayer) {
    return getClient(applicationRegion, vendorPayer, null);
  }

  /**
   * Returns the {@code CspSmsClient} based on the specified region.
   * <p>
   * The client selection is determined by:
   * <ul>
   *   <li>Infrastructure region</li>
   *   <li>Application region -> TO-BE </li>
   *   <li>Application vendor (only applicable for Korea region) -> TO-BE </li>
   * </ul>
   */
  public CspSmsClient getClient(final ApplicationRegion region, final VendorPayer vendorPayer, final Pair<Integer, String> e164PhoneNumber) {
    if (Objects.isNull(region)) {
      return nhnSmsClient;
    }

    if (vendorPayer != null && vendorPayer.vendorType() == VendorType.AWS) {
      if (e164PhoneNumber != null && e164PhoneNumber.getLeft() == 1) {
        return nhnSmsClient;
      }
      return awsSmsClient;
    }
    return nhnSmsClient;
  }

  public SmsTargetType getSmsTargetType(ApplicationRegion region, SmsTargetType smsTargetType) {
    if (Objects.isNull(region)) {
      return SmsTargetType.NHN;
    }

    if (region == ApplicationRegion.KR) {
      return smsTargetType == null ? SmsTargetType.NHN : smsTargetType;
    }
    return SmsTargetType.AWS;
  }

}
