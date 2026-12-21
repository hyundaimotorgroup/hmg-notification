package com.hmg.notification.base.common.dto.admin.model.product;

import java.util.UUID;

public interface UpdateProduct {

  UUID productId();

  String name();

  String description();

  String corpNo();

  String gmdmCode();
}
