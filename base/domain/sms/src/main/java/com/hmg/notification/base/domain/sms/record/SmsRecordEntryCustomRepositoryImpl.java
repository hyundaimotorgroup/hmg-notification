package com.hmg.notification.base.domain.sms.record;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;

public class SmsRecordEntryCustomRepositoryImpl implements SmsRecordEntryCustomRepository{

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public Slice<SmsRecordEntryEntity> findSliceAll(Specification<SmsRecordEntryEntity> specification,
      Pageable pageable) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(SmsRecordEntryEntity.class);
    final var entry = query.from(SmsRecordEntryEntity.class);

    query.select(entry);

    final var predicate = specification.toPredicate(entry, query, cb);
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
