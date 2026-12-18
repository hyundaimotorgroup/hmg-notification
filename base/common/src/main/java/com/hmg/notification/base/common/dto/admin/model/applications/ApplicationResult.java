package com.hmg.notification.base.common.dto.admin.model.applications;

import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;
import java.util.UUID;

public interface ApplicationResult extends Application, Creatable, Updatable {

  UUID applicationId();

  VendorPayerResult vendorPayer();

}
