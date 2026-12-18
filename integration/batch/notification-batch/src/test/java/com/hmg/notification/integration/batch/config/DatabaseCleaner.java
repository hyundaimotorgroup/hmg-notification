package com.hmg.notification.integration.batch.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DatabaseCleaner {

  @PersistenceContext
  private EntityManager entityManager;

  private static final List<String> queries = new ArrayList<>();

  @Transactional
  public void cleanup() {
    if (queries.isEmpty()) {
      init();
    }

    entityManager.createNativeQuery("SET foreign_key_checks = false").executeUpdate();

    queries.stream()
        .map(entityManager::createNativeQuery)
        .forEach(Query::executeUpdate);

    entityManager.createNativeQuery("SET foreign_key_checks = true").executeUpdate();
  }

  private void init() {
    queries.add("TRUNCATE products");
    queries.add("TRUNCATE api_keys");
    queries.add("TRUNCATE email_applications");
    queries.add("TRUNCATE email_template_entries");
    queries.add("TRUNCATE email_template_payloads");
    queries.add("TRUNCATE email_template_attachments");
    queries.add("TRUNCATE kakaotalk_applications");
    queries.add("TRUNCATE kakaotalk_template_buttons");
    queries.add("TRUNCATE kakaotalk_template_represent_links");
    queries.add("TRUNCATE kakaotalk_templates");
    queries.add("TRUNCATE push_applications");
    queries.add("TRUNCATE push_template_entries");
    queries.add("TRUNCATE push_template_payloads");
    queries.add("TRUNCATE sms_applications");
    queries.add("TRUNCATE sms_template_entries");
    queries.add("TRUNCATE sms_template_payloads");
  }
}
