package com.hmg.notification.base.domain.push.template;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.Set;
import java.util.UUID;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.transaction.annotation.Transactional;

public class PushTemplateCustomRepositoryImpl implements PushTemplateCustomRepository{

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  @Transactional(readOnly = true)
  public Slice<UUID> findIdsWithLocaleAndEnabledTrue(
      final Specification<PushTemplateEntryEntity> specs,
      final String locale,
      final Set<String> sectors,
      final Pageable pageable) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(UUID.class);
    final var entry = query.from(PushTemplateEntryEntity.class);

    query.select(entry.get("id"));

    var enabledSpec = cb.equal(entry.get("enabled"), true);
    Predicate predicate = cb.and(specs.toPredicate(entry, query, cb), enabledSpec) ;
    if (StringUtils.isNotBlank(locale)) {
      final var subQuery = query.subquery(Long.class);
      final var payloads = subQuery.from(PushTemplatePayloadWithEntryEntity.class);
      subQuery.select(payloads.get("entry").get("id"));
      subQuery.where(
          cb.equal(payloads.get("entry").get("id"), entry.get("id")),
          cb.equal(payloads.get("locale"), locale),
          cb.equal(payloads.get("archived"), false)
      );
      predicate = cb.and(predicate, cb.exists(subQuery));
    }

    if (!PredefinedSector.containsPrivileged(sectors)) {
      final var sectorIntersection = resourceSectorTemplateIntersection(
          cb,
          entry,
          sectors);
      query.where(predicate, sectorIntersection);
    } else {
      query.where(
          cb.and(predicate));
    }

    final var orders = QueryUtils.toOrders(pageable.getSort(), entry, cb);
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

  private static Predicate resourceSectorTemplateIntersection(
      final CriteriaBuilder cb,
      final Root<PushTemplateEntryEntity> entry,
      final Set<String> sectors) {
    final var sectorPredicates = ArrayUtils.addAll(
        Streams.of(sectors)
            .map(sector -> cb.like(entry.get("sectors").get("name"), sector + "%"))
            .toArray(Predicate[]::new),
        cb.equal(entry.get("sectors").get("name"), PredefinedSector.ALL.name()));

    return cb.and(
        cb.equal(entry.get("applicationId"), entry.get("sectors").get("resourceId")),
        cb.equal(entry.get("sectors").get("applicationType"), ApplicationType.PUSH.name()),
        cb.equal(entry.get("sectors").get("resourceType"), SectoredResourceType.TEMPLATE.name()),
        cb.equal(entry.get("sectors").get("deleted"), false),
        cb.or(sectorPredicates));
  }
}
