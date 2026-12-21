package com.hmg.notification.base.common.dto.kakaotalk.enumerate;

public enum TemplateRegistrationStatus {
  REQUESTED, // 요청
  UNDER_INSPECTION, // 검수 중
  APPROVED, // 승인
  REJECTED; // 반려

  public static TemplateRegistrationStatus convert(String nhnTemplateStatus) {
    return switch (nhnTemplateStatus) {
      case "TSC01" -> TemplateRegistrationStatus.REQUESTED;
      case "TSC02" -> TemplateRegistrationStatus.UNDER_INSPECTION;
      case "TSC03" -> TemplateRegistrationStatus.APPROVED;
      case "TSC04" -> TemplateRegistrationStatus.REJECTED;
      default -> null;
    };
  }
}
