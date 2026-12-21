package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntity;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntitySimpleImpl;
import com.hmg.notification.base.domain.kakaotalk.sector.model.entity.KakaotalkResourceSectorEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
public class KakaotalkRecordCustomRepositoryImpl implements KakaotalkRecordCustomRepository {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  @Transactional(readOnly = true)
  public Slice<KakaotalkRecordEntitySimpleImpl> findAll(
      final Specification<KakaotalkRecordEntitySimpleImpl> spec,
      final Set<String> sectors,
      final Pageable pageable) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(KakaotalkRecordEntitySimpleImpl.class);
    final var record = query.from(KakaotalkRecordEntitySimpleImpl.class);

    query.select(record);

    final var predicate = spec.toPredicate(record, query, cb);
    if (predicate != null) {
      applySectoredQuery(query, predicate, cb, record, sectors);
    }

    List<Order> orders = QueryUtils.toOrders(pageable.getSort(), record, cb);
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
  public KakaotalkRecordEntity findOne(Specification<KakaotalkRecordEntity> spec, Set<String> sectors) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(KakaotalkRecordEntity.class);
    final var record = query.from(KakaotalkRecordEntity.class);

    query.select(record);

    final var predicate = spec.toPredicate(record, query, cb);
    if (predicate != null) {
      applySectoredQuery(query, predicate, cb, record, sectors);
    }

    final var typedQuery = entityManager.createQuery(query);
    return typedQuery.getSingleResult();
  }

  private static <ENTITY> void applySectoredQuery(
      CriteriaQuery<ENTITY> query,
      Predicate predicate,
      CriteriaBuilder cb,
      Root<ENTITY> record,
      Set<String> sectors) {
    if (!PredefinedSector.containsPrivileged(sectors)) {
      final var applicationSector = query.from(KakaotalkResourceSectorEntity.class);
      final var templateSector = query.from(KakaotalkResourceSectorEntity.class);

      final var applicationSectorIntersection = resourceSectorIntersection(
          cb,
          record,
          applicationSector,
          sectors);
      final var templateSectorIntersection = resourceSectorIntersection(
          cb,
          record,
          templateSector,
          sectors);

      query.where(
          predicate,
          applicationSectorIntersection,
          templateSectorIntersection);
    } else {
      query.where(predicate);
    }
  }

  private static <ENTITY> Predicate resourceSectorIntersection(
      final CriteriaBuilder cb,
      final Root<ENTITY> record,
      final Root<KakaotalkResourceSectorEntity> resourceSector,
      final Set<String> sectors) {
    final var sectorPredicates = ArrayUtils.addAll(
        Streams.of(sectors)
            .map(sector -> cb.like(resourceSector.get("name"), sector + "%"))
            .toArray(Predicate[]::new),
        cb.equal(resourceSector.get("name"), PredefinedSector.ALL.name()));

    return cb.and(
        cb.equal(record.get("applicationId"), resourceSector.get("resourceId")),
        cb.equal(resourceSector.get("applicationType"), ApplicationType.KAKAOTALK.name()),
        cb.equal(resourceSector.get("resourceType"), SectoredResourceType.APPLICATION.name()),
        cb.equal(resourceSector.get("deleted"), false),
        cb.or(sectorPredicates));
  }
}