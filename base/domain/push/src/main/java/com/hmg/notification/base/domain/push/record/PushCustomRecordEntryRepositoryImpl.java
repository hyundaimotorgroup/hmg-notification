package com.hmg.notification.base.domain.push.record;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;

public class PushCustomRecordEntryRepositoryImpl implements PushCustomRecordEntryRepository {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public Slice<PushRecordEntryEntity> findSliceAll(Specification<PushRecordEntryEntity> specs,
      Pageable pageable) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(PushRecordEntryEntity.class);
    final var entry = query.from(PushRecordEntryEntity.class);

    query.select(entry);

    final var predicate = specs.toPredicate(entry, query, cb);
    query.where(predicate);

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
}
