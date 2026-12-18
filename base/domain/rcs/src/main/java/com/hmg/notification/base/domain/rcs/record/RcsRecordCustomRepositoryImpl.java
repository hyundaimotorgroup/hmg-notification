package com.hmg.notification.base.domain.rcs.record;

import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.domain.rcs.record.model.entity.RcsRecordEntity;
import com.hmg.notification.base.domain.rcs.sector.model.entity.RcsResourceSectorEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.Set;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.transaction.annotation.Transactional;

public class RcsRecordCustomRepositoryImpl implements RcsRecordCustomRepository {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  @Transactional(readOnly = true)
  public Slice<RcsRecordEntity> findAll(
      final Specification<RcsRecordEntity> spec,
      final Set<String> sectors,
      final Pageable pageable) {

    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(RcsRecordEntity.class);
    final var record = query.from(RcsRecordEntity.class);

    query.select(record);

    final var predicate = spec.toPredicate(record, query, cb);
    if (predicate != null) {
      applySectoredQuery(query, predicate, cb, record, sectors);
    }

    final var orders = QueryUtils.toOrders(pageable.getSort(), record, cb);
    query.orderBy(orders);

    final var typedQuery = entityManager.createQuery(query);
    typedQuery.setFirstResult((int) pageable.getOffset());
    typedQuery.setMaxResults(pageable.getPageSize() + 1);

    final var result = typedQuery.getResultList();
    final var hasNext = result.size() > pageable.getPageSize();
    if (hasNext) {
      result.remove(result.size() - 1);
    }

    return new SliceImpl<>(result, pageable, hasNext);
  }

  private static void applySectoredQuery(
      CriteriaQuery<RcsRecordEntity> query,
      Predicate predicate,
      CriteriaBuilder cb,
      Root<RcsRecordEntity> record,
      Set<String> sectors) {
    if (!PredefinedSector.containsPrivileged(sectors)) {
      final var applicationSector = query.from(RcsResourceSectorEntity.class);
      final var templateSector = query.from(RcsResourceSectorEntity.class);

      final var applicationSectorIntersection = resourceSectorIntersection(
          cb,
          record,
          applicationSector,
          SectoredResourceType.APPLICATION,
          sectors);
      final var templateSectorIntersection = resourceSectorIntersection(
          cb,
          record,
          templateSector,
          SectoredResourceType.TEMPLATE,
          sectors);

      query.where(
          predicate,
          applicationSectorIntersection,
          templateSectorIntersection);
    } else {
      query.where(predicate);
    }
  }

  private static Predicate resourceSectorIntersection(
      final CriteriaBuilder cb,
      final Root<RcsRecordEntity> record,
      final Root<RcsResourceSectorEntity> resourceSector,
      final SectoredResourceType sectoredResourceType,
      final Set<String> sectors) {
    final var sectorPredicates = ArrayUtils.addAll(
        Streams.of(sectors)
            .map(sector -> cb.like(resourceSector.get("name"), sector + "%"))
            .toArray(Predicate[]::new),
        cb.equal(resourceSector.get("name"), PredefinedSector.ALL.name()));

    return cb.and(
        cb.equal(record.get("applicationId"), resourceSector.get("resourceId")),
        cb.equal(resourceSector.get("applicationType"), ApplicationType.RCS.name()),
        cb.equal(resourceSector.get("resourceType"), sectoredResourceType.name()),
        cb.equal(resourceSector.get("deleted"), false),
        cb.or(sectorPredicates));
  }
}
