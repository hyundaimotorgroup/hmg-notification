package com.hmg.notification.base.domain.admin.applications.rcs.model;

import com.hmg.notification.base.domain.admin.applications.rcs.model.entity.RcsApplicationEntity;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.domain.Specification;

public interface RcsApplicationCustomRepository {

  List<RcsApplicationEntity> findAll(Specification<RcsApplicationEntity> specs, Set<String> sectors);
}
