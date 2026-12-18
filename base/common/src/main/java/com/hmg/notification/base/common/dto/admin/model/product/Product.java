package com.hmg.notification.base.common.dto.admin.model.product;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.ProductStatusType;
import java.util.UUID;

public interface Product {

  UUID productId();

  String name();

  String description();

  PhaseType phase();

  ProductStatusType status();

  String corpNo();

  String gmdmCode();

  Boolean enabled();
}
