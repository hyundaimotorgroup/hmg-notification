package com.hmg.notification.integration.api.email.model.communication.send;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record SyncSendSingleRequest(
    @Email(message = "[Request Body] {email} must have email format")
    @NotBlank(message = "[Request Body] {email} must be given")
    String email,
    String name,
    @Hidden
    FromRequest from,
    Map<
        @NotBlank(message = "[Request Body] key of {parameters} must be given") String,
        @NotNull(message = "[Request Body] value of {parameters} must be given") String>
        parameters) {

  public SyncSendSingleRequest(String email, String name, FromRequest from, Map<String, String> parameters) {
    this.email = email != null ? email.trim() : null;
    this.name = name;
    this.from = from;
    this.parameters = parameters;
  }
}
