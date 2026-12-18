package com.hmg.notification.integration.api.email.model.communication.send;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

public record SyncSendMultipleRequest(
    @Email(message = "[Request Body] {email} must have email format")
    @NotBlank(message = "[Request Body] {email} must be given")
    String email,
    String name,
    Map<
        @NotBlank(message = "[Request Body] key of {parameters} must be given") String,
        @NotNull(message = "[Request Body] value of {parameters} must be given") String>
    parameters) {

  public SyncSendMultipleRequest(String email, String name, Map<String, String> parameters) {
    this.email = email != null ? email.trim() : null;
    this.name = name;
    this.parameters = parameters;
  }
}
