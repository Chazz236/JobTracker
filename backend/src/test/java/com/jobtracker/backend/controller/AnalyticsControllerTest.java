package com.jobtracker.backend.controller;

import com.jobtracker.backend.dto.AnalyticsDetailResponseDTO;
import com.jobtracker.backend.dto.AnalyticsSummaryResponseDTO;
import com.jobtracker.backend.model.JobStatus;
import com.jobtracker.backend.service.AnalyticsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnalyticsController.class)
public class AnalyticsControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyticsService analyticsService;

    @Nested
    @DisplayName("Get Analytics Summary API")
    class GetAnalyticsSummaryTests {
        @Test
        @DisplayName("GET /api/analytics/summary - Should return analytics summary")
        void shouldReturnAnalyticsSummary() throws Exception {
            Map<JobStatus, Long> statusCounts = Map.of(
                    JobStatus.APPLIED, 5L,
                    JobStatus.INTERVIEWING, 2L,
                    JobStatus.REJECTED, 3L
            );
            AnalyticsSummaryResponseDTO analytics = new AnalyticsSummaryResponseDTO(
                    10L,
                    statusCounts,
                    3L,
                    2.5,
                    5L
            );

            when(analyticsService.getAnalyticsSummary()).thenReturn(analytics);

            mockMvc.perform(get("/api/analytics/summary")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalApplications").value(10))
                    .andExpect(jsonPath("$.countByStatus.APPLIED").value(5))
                    .andExpect(jsonPath("$.countByStatus.REJECTED").value(3))
                    .andExpect(jsonPath("$.appliedThisWeek").value(3))
                    .andExpect(jsonPath("$.averageApplicationsPerWeek").value(2.5))
                    .andExpect(jsonPath("$.daysSinceLastApplication").value(5));
            verify(analyticsService).getAnalyticsSummary();
        }

        @Test
        @DisplayName("GET /api/analytics/summary - Should return empty values when no applications exist")
        void shouldReturnEmptyAnalyticsSummary() throws Exception {
            AnalyticsSummaryResponseDTO analytics = new AnalyticsSummaryResponseDTO(
                    0L,
                    Map.of(),
                    0L,
                    0.0,
                    null
            );

            when(analyticsService.getAnalyticsSummary()).thenReturn(analytics);

            mockMvc.perform(get("/api/analytics/summary"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalApplications").value(0))
                    .andExpect(jsonPath("$.countByStatus").isEmpty())
                    .andExpect(jsonPath("$.appliedThisWeek").value(0))
                    .andExpect(jsonPath("$.averageApplicationsPerWeek").value(0.0))
                    .andExpect(jsonPath("$.daysSinceLastApplication").value(nullValue()));
            verify(analyticsService).getAnalyticsSummary();
        }
    }

    @Nested
    @DisplayName("Get Analytics Detail API")
    class GetAnalyticsDetailTests {
        @Test
        @DisplayName("GET /api/analytics/detail - Should return analytics detail")
        void shouldReturnAnalyticsDetail() throws Exception {
            Map<String, Map<JobStatus, Long>> companyCounts = Map.of(
                    "Google", Map.of(
                            JobStatus.APPLIED, 10L,
                            JobStatus.REJECTED, 2L
                    ),
                    "Apple", Map.of(
                            JobStatus.APPLIED, 3L
                    )
            );
            Map<String, Map<JobStatus, Long>> locationCounts = Map.of(
                    "Toronto", Map.of(
                            JobStatus.APPLIED, 5L,
                            JobStatus.REJECTED, 2L
                    ),
                    "Brampton", Map.of(
                            JobStatus.APPLIED, 2L
                    )
            );
            List<AnalyticsDetailResponseDTO.DateCount> dateCounts = List.of(
                    new AnalyticsDetailResponseDTO.DateCount(
                            LocalDate.of(2026, 4, 1),
                            5L
                    ),
                    new AnalyticsDetailResponseDTO.DateCount(
                            LocalDate.of(2026, 5, 2),
                            2L
                    )
            );

            AnalyticsDetailResponseDTO analytics = new AnalyticsDetailResponseDTO(
                    companyCounts,
                    locationCounts,
                    dateCounts
            );

            when(analyticsService.getAnalyticsDetail()).thenReturn(analytics);

            mockMvc.perform(get("/api/analytics/detail")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.applicationsByCompany.Google.APPLIED").value(10))
                    .andExpect(jsonPath("$.applicationsByCompany.Google.REJECTED").value(2))
                    .andExpect(jsonPath("$.applicationsByCompany.Apple.APPLIED").value(3))
                    .andExpect(jsonPath("$.applicationsByLocation.Toronto.APPLIED").value(5))
                    .andExpect(jsonPath("$.applicationsByLocation.Toronto.REJECTED").value(2))
                    .andExpect(jsonPath("$.applicationsByLocation.Brampton.APPLIED").value(2))
                    .andExpect(jsonPath("$.applicationsOverTime[0].date").value("2026-04-01"))
                    .andExpect(jsonPath("$.applicationsOverTime[0].count").value(5))
                    .andExpect(jsonPath("$.applicationsOverTime[1].date").value("2026-05-02"))
                    .andExpect(jsonPath("$.applicationsOverTime[1].count").value(2));
            verify(analyticsService).getAnalyticsDetail();
        }

        @Test
        @DisplayName("GET /api/analytics/detail - Should return empty values when no applications exist")
        void shouldReturnEmptyAnalyticsDetail() throws Exception {
            AnalyticsDetailResponseDTO analytics = new AnalyticsDetailResponseDTO(
                    Map.of(),
                    Map.of(),
                    List.of()
            );

            when(analyticsService.getAnalyticsDetail()).thenReturn(analytics);

            mockMvc.perform(get("/api/analytics/detail"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.applicationsByCompany").isEmpty())
                    .andExpect(jsonPath("$.applicationsByLocation").isEmpty())
                    .andExpect(jsonPath("$.applicationsOverTime").isEmpty());
            verify(analyticsService).getAnalyticsDetail();
        }
    }
}
