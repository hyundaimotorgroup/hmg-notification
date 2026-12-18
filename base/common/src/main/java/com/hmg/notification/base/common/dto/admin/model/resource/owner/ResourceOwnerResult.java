package com.hmg.notification.base.common.dto.admin.model.resource.owner;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;

public interface ResourceOwnerResult extends ResourceOwner, Creatable, Updatable {

  Long id();

}
