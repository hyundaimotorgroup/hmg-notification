package com.hmg.notification.modules.csp.aws.clients;

import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;

record AwsPayerIdentity(String accountId, String region) {

    static AwsPayerIdentity of(final String arnString) {
      final var arn = AwsArnUtils.parseArn(arnString);
      return new AwsPayerIdentity(AwsArnUtils.accountId(arn), AwsArnUtils.region(arn));
    }

    static AwsPayerIdentity of(final VendorPayer vendorPayer, final String region) {
      return new AwsPayerIdentity(vendorPayer.vendorId(), region);
    }
  }