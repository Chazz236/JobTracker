package com.jobtracker.backend.dto;

import com.jobtracker.backend.model.JobStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record AnalyticsDetailResponseDTO(
        @Schema(description = "Number of applications submitted to each company, grouped by their current application status", example = "{\"Google\":{\"APPLIED\":5,\"INTERVIEWING\":2,\"REJECTED\":3}}")
        Map<String, Map<JobStatus, Long>> applicationsByCompany,

        @Schema(description = "Number of applications submitted for each job location, grouped by their current application status", example = "{\"Toronto, Canada\":{\"APPLIED\":5,\"INTERVIEWING\":2,\"REJECTED\":3}}")
        Map<String, Map<JobStatus, Long>> applicationsByLocation,

        @Schema(description = "Number of applications submitted during each time period", example = "[{\"date\":\"2026-04-01\",\"count\":5}]")
        List<DateCount> applicationsOverTime
) {
        public record DateCount(LocalDate date, Long count) { }
}
