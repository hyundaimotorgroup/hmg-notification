package com.hmg.notification.base.domain.admin.billings;

import static com.hmg.notification.infra.datasource.rdbms.TransactionRoutingDataSourceConfig.ADMIN_ENTITY_MANAGER_FACTORY;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;

@Slf4j
public class BillingKeyCustomRepositoryImpl implements BillingKeyCustomRepository{

  @PersistenceContext(unitName = ADMIN_ENTITY_MANAGER_FACTORY)
  private EntityManager entityManager;

  @Override
  public Slice<BillingKeyEntity> findAllByProductIdAndBillingKey(
      Specification<BillingKeyEntity> specification, Pageable pageable) {
    final var cb = entityManager.getCriteriaBuilder();
    final var query = cb.createQuery(BillingKeyEntity.class);
    final var billingKey = query.from(BillingKeyEntity.class);

    final var predicate = specification.toPredicate(billingKey, query, cb);
    var orders = QueryUtils.toOrders(pageable.getSort(), billingKey, cb);

    query.select(billingKey).where(predicate).orderBy(orders);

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
