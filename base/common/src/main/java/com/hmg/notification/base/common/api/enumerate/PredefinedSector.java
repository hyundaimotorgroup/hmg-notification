package com.hmg.notification.base.common.api.enumerate;

import java.util.Collection;
import java.util.Set;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.stream.Streams;

public enum PredefinedSector {
  ALL, UNKNOWN;

  public static final Set<String> PRIVILEGED_SECTORS = Set.of(ALL.name());

  public static boolean containsPrivileged(final Collection<String> sectors) {
    return Streams.of(sectors)
        .anyMatch(s -> s.equalsIgnoreCase(ALL.name()));
  }

  public static boolean isApproved(
      final Collection<String> sectors,
      final Collection<String> applicants) {
    return (CollectionUtils.isNotEmpty(sectors) &&
            CollectionUtils.containsAny(sectors, ALL.name())) ||
           (CollectionUtils.isNotEmpty(applicants) &&
            CollectionUtils.containsAny(applicants, ALL.name())) ||
           (CollectionUtils.isNotEmpty(sectors) &&
            CollectionUtils.isNotEmpty(applicants) &&
            CollectionUtils.containsAny(sectors, applicants));
  }
}
