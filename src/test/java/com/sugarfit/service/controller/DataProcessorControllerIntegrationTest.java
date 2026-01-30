package com.sugarfit.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sugarfit.service.dto.ProcessDataRequest;
import com.sugarfit.service.service.DataProcessingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for DataProcessorController.
 * Tests the full request-response cycle including validation and error handling.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class DataProcessorControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DataProcessingService dataProcessingService;

    @Test
    public void testProcessDataSuccess() throws Exception {
        ProcessDataRequest request = ProcessDataRequest.builder()
                .userId("user123")
                .value(42)
                .build();

        mockMvc.perform(post("/api/example")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("SUCCESS")))
                .andExpect(jsonPath("$.requestId").exists());
    }

    @Test
    public void testProcessDataMissingUserId() throws Exception {
        String request = "{ \"value\": 42 }";

        mockMvc.perform(post("/api/example")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testProcessDataMissingValue() throws Exception {
        String request = "{ \"userId\": \"user123\" }";

        mockMvc.perform(post("/api/example")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("VALIDATION_ERROR")));
    }
}
