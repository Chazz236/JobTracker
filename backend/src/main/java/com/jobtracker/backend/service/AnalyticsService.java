package com.jobtracker.backend.service;

import com.jobtracker.backend.dto.AnalyticsDetailResponseDTO;
import com.jobtracker.backend.dto.AnalyticsSummaryResponseDTO;
import com.jobtracker.backend.model.JobStatus;
import com.jobtracker.backend.repository.ApplicationDateCount;
import com.jobtracker.backend.repository.CompanyStatusCount;
import com.jobtracker.backend.repository.JobRepository;
import com.jobtracker.backend.repository.JobStatusCount;
import com.jobtracker.backend.repository.LocationStatusCount;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Service class for analytics business logic
 * Handles data transfer between the analytics controller and job repository
 */
@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final JobRepository jobRepository;

    public AnalyticsSummaryResponseDTO getAnalyticsSummary() {
        List<JobStatusCount> counts = jobRepository.countJobsByStatus();
        Map<JobStatus, Long> countByStatus = counts.stream()
                .collect(Collectors.toMap(
                        JobStatusCount::getStatus,
                        JobStatusCount::getCount
                ));

        Long totalApplications = countByStatus.values().stream()
                .mapToLong(Long::longValue)
                .sum();

        LocalDate today = LocalDate.now();
        LocalDate startWeek = today.with(DayOfWeek.MONDAY);
        Long appliedThisWeek = jobRepository.countApplicationsBetweenDates(
                startWeek,
                today.plusDays(1));

        Long previousEightWeeksApplications = jobRepository.countApplicationsBetweenDates(
                startWeek.minusWeeks(8),
                startWeek);
        Double averageApplicationsPerWeek = previousEightWeeksApplications / 8.0;

        Long daysSinceLastApplication = jobRepository.findMostRecentApplication()
                .map(date -> ChronoUnit.DAYS.between(date, today))
                .orElse(null);

        return new AnalyticsSummaryResponseDTO(
                totalApplications,
                countByStatus,
                appliedThisWeek,
                averageApplicationsPerWeek,
                daysSinceLastApplication
        );
    }

    public AnalyticsDetailResponseDTO getAnalyticsDetail() {
        List<CompanyStatusCount> companyCounts = jobRepository.countApplicationsByCompanyAndStatus();
        Map<String, Map<JobStatus, Long>> applicationsByCompany = companyCounts.stream()
                .collect(Collectors.groupingBy(
                        CompanyStatusCount::getCompanyName,
                        Collectors.toMap(
                                CompanyStatusCount::getStatus,
                                CompanyStatusCount::getCount
                        )
                ));

        List<LocationStatusCount> locationCounts = jobRepository.countApplicationsByLocationAndStatus();
        Map<String, Map<JobStatus, Long>> applicationsByLocation = locationCounts.stream()
                .collect(Collectors.groupingBy(
                        LocationStatusCount::getLocation,
                        Collectors.toMap(
                                LocationStatusCount::getStatus,
                                LocationStatusCount::getCount
                        )
                ));

        List<ApplicationDateCount> dateCounts =
                jobRepository.countApplicationsByDate();
        List<AnalyticsDetailResponseDTO.DateCount> applicationsOverTime = dateCounts.stream()
                .map(count -> new AnalyticsDetailResponseDTO.DateCount(
                        count.getDate(),
                        count.getCount()
                ))
                .toList();

        return new AnalyticsDetailResponseDTO(
                applicationsByCompany,
                applicationsByLocation,
                applicationsOverTime
        );
    }
}
