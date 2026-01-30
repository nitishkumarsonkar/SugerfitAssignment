package com.sugarfit.service.service;

import com.sugarfit.service.domain.ProcessedData;
import com.sugarfit.service.dto.ProcessDataRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Service layer for data processing business logic.
 * This service handles the core processing of incoming data.
 *
 * Design Note: Currently uses in-memory storage (CopyOnWriteArrayList for thread-safety).
 * For production with persistent storage, integrate with a repository layer and database.
 */
@Slf4j
@Service
public class DataProcessingService {

    private final List<ProcessedData> dataStore = new CopyOnWriteArrayList<>();

    /**
     * Processes incoming data request and generates a unique request ID.
     *
     * @param request the incoming data processing request
     * @return the processed data with a unique ID
     */
    public ProcessedData processData(ProcessDataRequest request) {
        log.info("Processing data request for userId: {}, value: {}", request.getUserId(), request.getValue());

        // Create and store the processed data
        ProcessedData processedData = ProcessedData.create(request.getUserId(), request.getValue());
        dataStore.add(processedData);

        log.info("Data processed successfully with requestId: {}", processedData.getId());
        return processedData;
    }

    /**
     * Retrieves all processed data records.
     * Useful for monitoring and debugging in development environments.
     *
     * @return list of all processed data
     */
    public List<ProcessedData> getAllProcessedData() {
        return new ArrayList<>(dataStore);
    }

    /**
     * Retrieves processed data count.
     *
     * @return number of records processed
     */
    public int getProcessedDataCount() {
        return dataStore.size();
    }
}
