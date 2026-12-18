package com.hmg.notification.base.domain.pipeline.record;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordEntity;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

class PipelineRecordSpecs {

  static Specification<PipelineRecordEntity> equalProductId(final UUID productId) {
    return (root, query, cb) -> cb.equal(root.get("productId"), productId);
  }

  static Specification<PipelineRecordEntity> equalRecordId(final UUID recordId) {
    return (root, query, cb) -> cb.equal(root.get("id"), recordId);
  }

  static Specification<PipelineRecordEntity> equalPipelineId(final UUID pipelineId) {
    return (root, query, cb) -> cb.equal(root.get("pipelineId"), pipelineId);
  }

  static Specification<PipelineRecordEntity> equalPipelineName(final String pipelineName) {
    return (root, query, cb) -> cb.equal(root.get("pipelineName"), pipelineName);
  }

  static Specification<PipelineRecordEntity> equalsReceiverNumber(final String phoneNumber) {
    return (root, query, cb) -> cb.equal(root.get("receiverNumber"), phoneNumber);
  }

  static Specification<PipelineRecordEntity> equalBillingKey(final String billingKey) {
    return (root, query, cb) -> cb.equal(root.get("billingKey"), billingKey);
  }

  static Specification<PipelineRecordEntity> equalStatus(final PipelineRecordStatus status) {
    return (root, query, cb) -> cb.equal(root.get("pipelineStatus"), status.name());
  }

  static Specification<PipelineRecordEntity> betweenCreatedAt(final ZonedDateTime from, final ZonedDateTime to) {
    return (root, query, cb) -> cb.between(root.get("createdAt"), from, to);
  }
}