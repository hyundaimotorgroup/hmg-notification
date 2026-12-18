package com.hmg.notification.base.common.dto.push.model.device;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;
import java.util.List;

public interface PushDeviceWithAliasesResult extends PushDevice, Creatable, Updatable {

  List<String> aliases();
}
