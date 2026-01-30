package com.sugarfit.service.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain model representing processed data.
 * This entity can be extended with persistence logic when integrating with a database.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessedData {

    private String id;
    private String userId;
    private Integer value;
    private Instant processedAt;

    /**
     * Factory method to create a ProcessedData instance with auto-generated ID and timestamp.
     */
    public static ProcessedData create(String userId, Integer value) {
        return ProcessedData.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .value(value)
                .processedAt(Instant.now())
                .build();
    }
}
