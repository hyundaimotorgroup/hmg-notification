package com.hmg.notification.base.common.dto.admin.model.resource.owner;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.enumerate.ResourceType;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface ResourceOwner {

  String resource();

  String referenceId();

  ApplicationRegion region();

  VendorType vendor();

  String payer();

  ResourceType resourceType();

  UUID ownerProductId();

  Boolean isRegisteredByNotification();

  ZonedDateTime registeredAt();

}
