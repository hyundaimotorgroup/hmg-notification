package com.hmg.notification.base.domain.push.record;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.domain.push.sector.PushResourceSectorEntity;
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

public class PushCustomRecordRepositoryImpl implements PushCustomRecordRepository{

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  @Transactional(readOnly = true)
  public Slice<PushRecordEntity> findAll(Specification<PushRecordEntity> specification,
      Set<String> sectors, Pageable pageable) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(PushRecordEntity.class);
    final var record = query.from(PushRecordEntity.class);

    query.select(record);

    final var predicate = specification.toPredicate(record, query, cb);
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

  @Override
  @Transactional(readOnly = true)
  public PushRecordEntity findOne(
      final Specification<PushRecordEntity> specs, Set<String> sectors) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(PushRecordEntity.class);
    final var record = query.from(PushRecordEntity.class);

    query.select(record);

    final var predicate = specs.toPredicate(record, query, cb);
    if (predicate != null) {
      applySectoredQuery(query, predicate, cb, record, sectors);
    }

    final var typedQuery = entityManager.createQuery(query);
    return typedQuery.getSingleResult();
  }

  private void applySectoredQuery(
      CriteriaQuery<PushRecordEntity> query,
      Predicate predicate,
      CriteriaBuilder cb,
      Root<PushRecordEntity> record,
      Set<String> sectors) {
    if (!PredefinedSector.containsPrivileged(sectors)) {
      final var applicationSectors = query.from(PushResourceSectorEntity.class);
      final var templateSector = query.from(PushResourceSectorEntity.class);

      final var applicationSectorIntersection = resourceSectorIntersection(
          cb,
          record,
          applicationSectors,
          sectors);
      final var templateSectorIntersection = resourceSectorIntersection(
          cb,
          record,
          templateSector,
          sectors);

      query.where(
          predicate,
          applicationSectorIntersection,
          templateSectorIntersection
      );
    } else {
      query.where(predicate);
    }
  }

  private Predicate resourceSectorIntersection(
      final CriteriaBuilder cb,
      final Root<PushRecordEntity> record,
      final Root<PushResourceSectorEntity>  resourceSector,
      final Set<String> sectors) {
    final var sectorPredicates = ArrayUtils.addAll(
        Streams.of(sectors)
            .map(sector -> cb.like(resourceSector.get("name"), sector + "%"))
            .toArray(Predicate[]::new),
        cb.equal(resourceSector.get("name"), PredefinedSector.ALL.name()));

    return cb.and(
        cb.equal(record.get("applicationId"), resourceSector.get("resourceId")),
        cb.equal(resourceSector.get("applicationType"), ApplicationType.SMS.name()),
        cb.equal(resourceSector.get("resourceType"), SectoredResourceType.APPLICATION.name()),
        cb.equal(resourceSector.get("deleted"), false),
        cb.or(sectorPredicates));
  }
}
