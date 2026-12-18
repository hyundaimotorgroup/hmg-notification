package com.hmg.notification.integration.api.admin.model.communication.applications.email;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterLocalPartRequest(
    @NotBlank(message = "[Request Body] {fromName} must be given") String fromName,
    @Pattern(regexp = LOCAL_PART_REGEX, message = "[Request Body] {localPart} must be satisfying EMAIL local part; RFC 5422 3.4.1")
    @NotBlank(message = "[Request Body] {localPart} must be given") String localPart) {
  private static final String LOCAL_PART_REGEX = "[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\"";

}
