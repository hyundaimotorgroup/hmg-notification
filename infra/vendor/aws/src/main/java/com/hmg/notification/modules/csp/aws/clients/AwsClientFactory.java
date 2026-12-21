package com.hmg.notification.modules.csp.aws.clients;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.ApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import software.amazon.awssdk.awscore.AwsClient;

public interface AwsClientFactory<T extends AwsClient> {

  T getClient(ApplicationResult application);

  T getClient(VendorPayer payer, ApplicationRegion region);

  T getClient(String arn);

  T getDefaultClient();

}
