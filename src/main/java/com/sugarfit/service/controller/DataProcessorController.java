package com.sugarfit.service.controller;

import com.sugarfit.service.domain.ProcessedData;
import com.sugarfit.service.dto.ProcessDataRequest;
import com.sugarfit.service.dto.ProcessDataResponse;
import com.sugarfit.service.service.DataProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for data processing endpoints.
 * Handles incoming requests and delegates to the service layer.
 *
 * Design Pattern: Controller layer focuses on HTTP concerns (validation, response mapping)
 * while business logic resides in the service layer.
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DataProcessorController {

    private final DataProcessingService dataProcessingService;

    /**
     * Processes incoming data and returns a request ID.
     *
     * Endpoint: POST /example
     * Request: {"userId": "123", "value": 42}
     * Response: {"status": "SUCCESS", "requestId": "uuid-string"}
     *
     * @param request the incoming data processing request
     * @return response with status and requestId
     * @throws ValidationException if request is invalid
     */
    @PostMapping("/example")
    public ResponseEntity<ProcessDataResponse> processData(@Valid @RequestBody ProcessDataRequest request) {
        log.info("Received data processing request: userId={}, value={}", request.getUserId(), request.getValue());

        // Process data
        ProcessedData processedData = dataProcessingService.processData(request);

        // Build response
        ProcessDataResponse response = ProcessDataResponse.builder()
                .status("SUCCESS")
                .requestId(processedData.getId())
                .build();

        log.info("Data processing completed with requestId: {}", processedData.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
