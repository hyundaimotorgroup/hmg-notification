package com.hmg.notification.base.domain.pipeline.record;

import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;

public class PipelineRecordCustomRepositoryImpl implements PipelineRecordCustomRepository {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public Slice<PipelineRecordEntity> findSliceAll(
      final Specification<PipelineRecordEntity> specification,
      final Pageable pageable) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(PipelineRecordEntity.class);
    final var root = query.from(PipelineRecordEntity.class);

    query.select(root);

    final var predicate = specification.toPredicate(root, query, cb);
    query.where(predicate);

    final var orders = QueryUtils.toOrders(pageable.getSort(), root, cb);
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