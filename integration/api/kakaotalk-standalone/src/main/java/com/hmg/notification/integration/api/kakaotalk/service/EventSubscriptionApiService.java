package com.hmg.notification.integration.api.kakaotalk.service;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;
import com.hmg.notification.base.domain.event.message.EventSubscriptionService;
import com.hmg.notification.integration.api.kakaotalk.model.communication.event.RegisterSubscriptionRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.event.SubscriptionResponse;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.common.acl.AccessControlEntry;
import org.apache.kafka.common.acl.AclBinding;
import org.apache.kafka.common.acl.AclOperation;
import org.apache.kafka.common.acl.AclPermissionType;
import org.apache.kafka.common.resource.PatternType;
import org.apache.kafka.common.resource.ResourcePattern;
import org.apache.kafka.common.resource.ResourceType;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventSubscriptionApiService {

  private static final String KAFKA_USER_NAME = "User:notification-common-user";
  private static final String SUBSCRIPTION_TOPIC_NAME_FORMAT = "event_%s";
  private static final int PARTITION_NUMBER = 3;
  private static final int REPLICA_NUMBER= 1;

  private final EventSubscriptionService subscriptionService;
  private final AdminClient adminClient;

  public EventSubscriptionApiService(
      final EventSubscriptionService subscriptionService,
      final KafkaAdmin kafkaAdmin
  ) {
    this.subscriptionService = subscriptionService;
    this.adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties());
  }

  @Transactional
  public SubscriptionResponse registerSubscription(
      final UUID productId,
      final RegisterSubscriptionRequest body) {
    var isExists = subscriptionService.isAlreadySaved(productId);

    var groupId = UUID.randomUUID().toString();
    var topicName = String.format(SUBSCRIPTION_TOPIC_NAME_FORMAT, productId);
    grantAcl(topicName, groupId);
    if (!isExists) {
      registerNewTopic(topicName);
    }

    var result = subscriptionService.registerSubscription(
        productId,
        EnumUtils.getEnumIgnoreCase(NotificationType.class, body.notificationType()),
        EnumUtils.getEnumIgnoreCase(EventSubscriptionType.class, body.eventType()),
        groupId
    );

    return CommunicationUtils.toResponse(result);
  }

  @Transactional(readOnly = true)
  public List<SubscriptionResponse> getSubscriptions(
      final UUID productId) {
    final var result = subscriptionService.getAll(productId);

    return result.stream()
        .map(CommunicationUtils::toResponse)
        .toList();
  }

  private void registerNewTopic(final String topicName) {
      var topic = TopicBuilder
          .name(topicName)
          .partitions(PARTITION_NUMBER)
          .replicas(REPLICA_NUMBER)
          .build();
      adminClient.createTopics(List.of(topic));
  }

  private void grantAcl(final String topicName, final String groupId) {
    var topicResource = new ResourcePattern(
        ResourceType.TOPIC,
        topicName,
        PatternType.LITERAL);

    var groupResource = new ResourcePattern(
        ResourceType.GROUP,
        groupId,
        PatternType.PREFIXED
    );

    var topicReadAclEntry = new AccessControlEntry(KAFKA_USER_NAME, "*", AclOperation.READ,
        AclPermissionType.ALLOW);
    var topicDescribeAclEntry = new AccessControlEntry(KAFKA_USER_NAME, "*", AclOperation.DESCRIBE,
        AclPermissionType.ALLOW);
    var groupReadAclEntry = new AccessControlEntry(KAFKA_USER_NAME, "*", AclOperation.READ,
        AclPermissionType.ALLOW);

    var bindings = List.of(
        new AclBinding(topicResource, topicReadAclEntry),
        new AclBinding(topicResource, topicDescribeAclEntry),
        new AclBinding(groupResource, groupReadAclEntry)
    );

    adminClient.createAcls(bindings);
  }

  @Transactional
  public void deleteSubscription(
      final UUID productId,
      final Integer subscriptionId) {
    subscriptionService.delete(productId, subscriptionId);
  }

  @Transactional
  public void unsubscribe(
      final UUID productId,
      final Integer subscriptionId) {
    subscriptionService.unsubscribe(productId, subscriptionId);
  }

  @Transactional
  public void subscribe(
      final UUID productId,
      final Integer subscriptionId
  ) {
    subscriptionService.subscribe(productId, subscriptionId);
  }
}
