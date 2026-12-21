package com.hmg.notification.base.common.dto.admin.model.product;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;

public interface RegisterProduct {

  String name();

  String description();

  PhaseType phase();

  String corpNo();

  String gmdmCode();
}
