package com.hmg.notification.base.domain.rcs.template;

import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.domain.rcs.sector.model.entity.RcsResourceSectorEntity;
import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplatePayloadEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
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

public class RcsTemplatePayloadWithEntryRepositoryImpl implements RcsTemplatePayloadWithEntryRepository {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  @Transactional(readOnly = true)
  public Slice<RcsTemplatePayloadEntity> findAll(
      final Specification<RcsTemplatePayloadEntity> spec,
      final Set<String> sectors,
      final Pageable pageable) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(RcsTemplatePayloadEntity.class);
    final var templates = query.from(RcsTemplatePayloadEntity.class);

    final var entry = templates.fetch("entry", JoinType.INNER);
    /*
      TODO: sectors JOIN할 때 sector가 여러개인 경우, Slice 구성 시 pageSize 크기만으로 필터링한다면 페이지 내 데이터 수가 달라질 위험성 있음
    ex)
      Template 1 - Sector A
      Template 2 - Sector A
      Template 2 - Sector B
     */
    entry.fetch("sectors", JoinType.LEFT);
    query.select(templates);

    final var predicate = spec.toPredicate(templates, query, cb);
    if (predicate != null) {
      applySectoredQuery(query, predicate, cb, templates, sectors);
    }

    final var orders = QueryUtils.toOrders(pageable.getSort(), templates, cb);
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
  public long countAll(
      final Specification<RcsTemplatePayloadEntity> spec,
      final Set<String> sectors) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(Long.class);
    final var templates = query.from(RcsTemplatePayloadEntity.class);

    query.select(cb.countDistinct(templates));

    final var predicate = spec.toPredicate(templates, query, cb);
    if (predicate != null) {
      applySectoredQuery(query, predicate, cb, templates, sectors);
    }

    return entityManager.createQuery(query).getSingleResult();
  }

  private static <ENTITY> void applySectoredQuery(
      CriteriaQuery<?> query,
      Predicate predicate,
      CriteriaBuilder cb,
      Root<ENTITY> template,
      Set<String> sectors) {
    if (!PredefinedSector.containsPrivileged(sectors)) {
      final var templateSector = query.from(RcsResourceSectorEntity.class);

      final var templateSectorIntersection = resourceSectorIntersection(
          cb,
          template,
          templateSector,
          sectors);

      query.where(predicate, templateSectorIntersection);
    } else {
      query.where(predicate);
    }
  }

  private static <ENTITY> Predicate resourceSectorIntersection(
      final CriteriaBuilder cb,
      final Root<ENTITY> template,
      final Root<RcsResourceSectorEntity> resourceSector,
      final Set<String> sectors) {
    final var sectorPredicates = ArrayUtils.addAll(
        Streams.of(sectors)
            .map(sector -> cb.like(resourceSector.get("name"), sector + "%"))
            .toArray(Predicate[]::new),
        cb.equal(resourceSector.get("name"), PredefinedSector.ALL.name()));

    return cb.and(
        cb.equal(template.get("entryId"), resourceSector.get("resourceId")),
        cb.equal(resourceSector.get("applicationType"), ApplicationType.RCS.name()),
        cb.equal(resourceSector.get("resourceType"), SectoredResourceType.TEMPLATE.name()),
        cb.equal(resourceSector.get("deleted"), false),
        cb.or(sectorPredicates));
  }
}