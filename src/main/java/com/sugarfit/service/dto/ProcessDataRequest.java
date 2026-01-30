package com.sugarfit.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for the Data Processor endpoint.
 * Represents incoming user data to be processed.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessDataRequest {

    @JsonProperty("userId")
    @NotBlank(message = "userId is required and cannot be empty")
    private String userId;

    @JsonProperty("value")
    @NotNull(message = "value is required")
    private Integer value;
}
