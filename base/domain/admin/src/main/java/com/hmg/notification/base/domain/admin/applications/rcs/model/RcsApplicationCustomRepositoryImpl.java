package com.hmg.notification.base.domain.admin.applications.rcs.model;

import static com.hmg.notification.infra.datasource.rdbms.TransactionRoutingDataSourceConfig.ADMIN_ENTITY_MANAGER_FACTORY;

import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.domain.admin.applications.rcs.model.entity.RcsApplicationEntity;
import com.hmg.notification.base.domain.admin.resource.sector.AdminResourceSectorEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

public class RcsApplicationCustomRepositoryImpl implements RcsApplicationCustomRepository {

  @PersistenceContext(unitName = ADMIN_ENTITY_MANAGER_FACTORY)
  private EntityManager entityManager;

  @Override
  @Transactional(readOnly = true)
  public List<RcsApplicationEntity> findAll(
      final Specification<RcsApplicationEntity> specs,
      final Set<String> sectors) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(RcsApplicationEntity.class);
    final var application = query.from(RcsApplicationEntity.class);

    query.select(application);

    final var predicate = specs.toPredicate(application, query, cb);
    if (predicate != null) {
      applySectoredQuery(query, predicate, cb, application, sectors);
    }

    final var typedQuery = entityManager.createQuery(query);

    return typedQuery.getResultList();
  }

  private static void applySectoredQuery(
      CriteriaQuery<RcsApplicationEntity> query,
      Predicate predicate,
      CriteriaBuilder cb,
      Root<RcsApplicationEntity> application,
      Set<String> sectors
  ) {
    if (!PredefinedSector.containsPrivileged(sectors)) {
      final var resourceSector = query.from(AdminResourceSectorEntity.class);
      final var sectorPredicates = ArrayUtils.addAll(
          Streams.of(sectors)
              .map(sector -> cb.like(resourceSector.get("name"), sector + "%"))
              .toArray(Predicate[]::new),
          cb.equal(resourceSector.get("name"), PredefinedSector.ALL.name())
      );
      final var sectorIntersection = cb.and(
              cb.equal(application.get("id"), resourceSector.get("resourceId")),
              cb.equal(resourceSector.get("applicationType"), ApplicationType.RCS.name()),
              cb.equal(resourceSector.get("resourceType"), SectoredResourceType.APPLICATION.name()),
              cb.equal(resourceSector.get("deleted"), false),
              cb.or(sectorPredicates));

      query.where(
          predicate,
          sectorIntersection
      );
    } else {
      query.where(predicate);
    }
  }
}
