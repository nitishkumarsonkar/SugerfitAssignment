package com.sugarfit.service.service;

import com.sugarfit.service.domain.ProcessedData;
import com.sugarfit.service.dto.ProcessDataRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DataProcessingService.
 * Tests the core business logic in isolation.
 */
public class DataProcessingServiceTest {

    private final DataProcessingService service = new DataProcessingService();

    @Test
    public void testProcessDataCreatesUniqueRequestIds() {
        ProcessDataRequest request1 = ProcessDataRequest.builder()
                .userId("user1")
                .value(10)
                .build();

        ProcessDataRequest request2 = ProcessDataRequest.builder()
                .userId("user2")
                .value(20)
                .build();

        ProcessedData result1 = service.processData(request1);
        ProcessedData result2 = service.processData(request2);

        assertNotNull(result1.getId());
        assertNotNull(result2.getId());
        assertNotEquals(result1.getId(), result2.getId());
    }

    @Test
    public void testProcessDataStoresData() {
        int initialCount = service.getProcessedDataCount();

        ProcessDataRequest request = ProcessDataRequest.builder()
                .userId("testUser")
                .value(99)
                .build();

        service.processData(request);

        assertEquals(initialCount + 1, service.getProcessedDataCount());
    }

    @Test
    public void testGetAllProcessedDataReturnsCorrectData() {
        ProcessDataRequest request = ProcessDataRequest.builder()
                .userId("user123")
                .value(42)
                .build();

        ProcessedData processed = service.processData(request);
        var allData = service.getAllProcessedData();

        assertTrue(allData.stream()
                .anyMatch(data -> data.getId().equals(processed.getId()) &&
                        data.getUserId().equals("user123") &&
                        data.getValue().equals(42)));
    }
}
