package com.sugarfit.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for the Data Processor endpoint.
 * Represents the successful result of processing user data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessDataResponse {

    @JsonProperty("status")
    private String status;

    @JsonProperty("requestId")
    private String requestId;
}
