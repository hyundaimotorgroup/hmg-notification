package com.hmg.notification.base.domain.admin.product;

import static com.hmg.notification.infra.datasource.rdbms.TransactionRoutingDataSourceConfig.ADMIN_ENTITY_MANAGER_FACTORY;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.domain.admin.product.model.dto.FullyQualifiedApiKeyDetailDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.JoinType;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class FullyQualifiedApiKeyCustomRepository {

  @PersistenceContext(unitName = ADMIN_ENTITY_MANAGER_FACTORY)
  private EntityManager entityManager;

  public FullyQualifiedApiKeyDetailDto getApiKey(final UUID productId, final UUID apiKey) {
    final var cb = entityManager.getCriteriaBuilder();
    final var cq = cb.createQuery(FullyQualifiedApiKeyDetailDto.class);
    final var apiKeyEntity = cq.from(FullyQualifiedApiKeyEntity.class);
    final var emailApplicationJoin = apiKeyEntity.join(
        "emailApplication",
        JoinType.LEFT);
    final var pushApplicationJoin = apiKeyEntity.join(
        "pushApplication",
        JoinType.LEFT);
    final var smsApplicationJoin = apiKeyEntity.join(
        "smsApplication",
        JoinType.LEFT);
    final var kakaotalkApplicationJoin = apiKeyEntity.join(
        "kakaotalkApplication",
        JoinType.LEFT);
    final var whatsAppApplicationJoin = apiKeyEntity.join(
        "whatsAppApplication",
        JoinType.LEFT);
    final var rcsApplicationJoin = apiKeyEntity.join(
        "rcsApplication",
        JoinType.LEFT);

    final var coalesceRegion = cb.coalesce()
        .value(emailApplicationJoin.get("region"))
        .value(pushApplicationJoin.get("region"))
        .value(smsApplicationJoin.get("region"))
        .value(kakaotalkApplicationJoin.get("region"))
        .value(whatsAppApplicationJoin.get("region"))
        .value(rcsApplicationJoin.get("region"));

    final var condition = cb.<String>selectCase()
        .when(
            emailApplicationJoin.isNotNull(),
            cb.literal(ApplicationType.EMAIL.name()))
        .when(
            pushApplicationJoin.isNotNull(),
            cb.literal(ApplicationType.PUSH.name()))
        .when(
            smsApplicationJoin.isNotNull(),
            cb.literal(ApplicationType.SMS.name()))
        .when(
            kakaotalkApplicationJoin.isNotNull(),
            cb.literal(ApplicationType.KAKAOTALK.name()))
        .when(whatsAppApplicationJoin.isNotNull(),
            cb.literal(ApplicationType.WHATSAPP.name()))
        .when(rcsApplicationJoin.isNotNull(),
            cb.literal(ApplicationType.RCS.name()))
        .otherwise(cb.nullLiteral(String.class));

    cq.select(cb.construct(
        FullyQualifiedApiKeyDetailDto.class,
        apiKeyEntity.get("id"),
        apiKeyEntity.get("productId"),
        apiKeyEntity.get("applicationId"),
        coalesceRegion,
        condition,
        apiKeyEntity.get("enabled"),
        apiKeyEntity.get("createdAt"),
        apiKeyEntity.get("createdBy"),
        apiKeyEntity.get("updatedAt"),
        apiKeyEntity.get("updatedBy")));
    cq.where(cb.and(
        cb.equal(
            apiKeyEntity.get("productId"),
            cb.parameter(
                UUID.class,
                "productId")),
        cb.equal(
            apiKeyEntity.get("id"),
            cb.parameter(
                UUID.class,
                "apiKey")),
        cb.equal(apiKeyEntity.get("enabled"), true)));

    final var query = entityManager.createQuery(cq);
    query.setParameter("productId", productId)
        .setParameter("apiKey", apiKey);
    return query.getSingleResult();
  }

}
