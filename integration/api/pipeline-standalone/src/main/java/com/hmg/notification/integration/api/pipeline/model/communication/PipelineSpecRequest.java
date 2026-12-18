package com.hmg.notification.integration.api.pipeline.model.communication;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.validation.annotation.Validated;

@Validated
public record PipelineSpecRequest(
    @NotBlank(message = "[Request Body] {name} must be given") String name,
    String description,
    @NotEmpty(message = "[Request Body] {steps} must have one or more elements")
    @NotNull(message = "[Request Body] {steps} must be given")
    List<@NotNull(message = "[Request Body] each element of {steps} must be given") PipelineStepCommunication> steps
) {

}
