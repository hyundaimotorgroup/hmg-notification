package com.hmg.notification.base.domain.admin.utils;

import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TestUtils {

  public static void removeAllRows(EntityManager entityManager, String... tableNames) {
    for (var tableName : tableNames) {
      var query = String.format("DELETE FROM %s", tableName);
      log.info("DELETING TABLE {}: {}", tableName, query);
      entityManager.createNativeQuery(query).executeUpdate();
    }
  }
}
