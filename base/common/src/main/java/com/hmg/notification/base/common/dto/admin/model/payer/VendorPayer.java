package com.hmg.notification.base.common.dto.admin.model.payer;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.util.List;

public interface VendorPayer {

  String payerName();

  VendorType vendorType();

  String vendorId();

  List<NotificationType> notificationTypes();

  List<ApplicationRegion> applicationRegions();

  List<VendorRegion> vendorRegions();

}
