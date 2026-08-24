package com.jobtracker.backend.service;

import com.jobtracker.backend.dto.AnalyticsDetailResponseDTO;
import com.jobtracker.backend.dto.AnalyticsSummaryResponseDTO;
import com.jobtracker.backend.model.JobStatus;
import com.jobtracker.backend.repository.ApplicationDateCount;
import com.jobtracker.backend.repository.CompanyStatusCount;
import com.jobtracker.backend.repository.JobRepository;
import com.jobtracker.backend.repository.JobStatusCount;
import com.jobtracker.backend.repository.LocationStatusCount;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AnalyticsServiceTest {
    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @Nested
    @DisplayName("Get Analytics Summary")
    class GetAnalyticsSummaryTests {
        @Test
        @DisplayName("Should return analytics summary")
        void shouldReturnAnalyticsSummary() {
            JobStatusCount appliedCount = Mockito.mock(JobStatusCount.class);
            JobStatusCount interviewingCount = Mockito.mock(JobStatusCount.class);
            JobStatusCount rejectedCount = Mockito.mock(JobStatusCount.class);
            LocalDate today = LocalDate.now();
            LocalDate startWeek = today.with(DayOfWeek.MONDAY);
            LocalDate eightWeeksAgo = startWeek.minusWeeks(8);

            when(appliedCount.getStatus()).thenReturn(JobStatus.APPLIED);
            when(appliedCount.getCount()).thenReturn(10L);

            when(interviewingCount.getStatus()).thenReturn(JobStatus.INTERVIEWING);
            when(interviewingCount.getCount()).thenReturn(3L);

            when(rejectedCount.getStatus()).thenReturn(JobStatus.REJECTED);
            when(rejectedCount.getCount()).thenReturn(5L);

            when(jobRepository.countJobsByStatus()).thenReturn(List.of(appliedCount, interviewingCount, rejectedCount));
            when(jobRepository.countApplicationsBetweenDates(startWeek, today.plusDays(1))).thenReturn(3L);
            when(jobRepository.countApplicationsBetweenDates(eightWeeksAgo, startWeek)).thenReturn(24L);
            when(jobRepository.findMostRecentApplication()).thenReturn(Optional.of(today.minusDays(5)));

            AnalyticsSummaryResponseDTO response = analyticsService.getAnalyticsSummary();

            assertThat(response).isNotNull();
            assertThat(response.totalApplications()).isEqualTo(18L);
            assertThat(response.countByStatus())
                    .hasSize(3)
                    .containsEntry(JobStatus.APPLIED, 10L)
                    .containsEntry(JobStatus.INTERVIEWING, 3L)
                    .containsEntry(JobStatus.REJECTED, 5L);
            assertThat(response.appliedThisWeek()).isEqualTo(3L);
            assertThat(response.averageApplicationsPerWeek()).isEqualTo(3.0);
            assertThat(response.daysSinceLastApplication()).isEqualTo(5L);
            verify(jobRepository).countJobsByStatus();
            verify(jobRepository).countApplicationsBetweenDates(startWeek, today.plusDays(1));
            verify(jobRepository).countApplicationsBetweenDates(eightWeeksAgo, startWeek);
            verify(jobRepository).findMostRecentApplication();
        }

        @Test
        @DisplayName("Should return empty analytics summary")
        void shouldReturnEmptyAnalyticsSummary() {
            LocalDate today = LocalDate.now();
            LocalDate startWeek = today.with(DayOfWeek.MONDAY);
            LocalDate eightWeeksAgo = startWeek.minusWeeks(8);

            when(jobRepository.countJobsByStatus()).thenReturn(List.of());
            when(jobRepository.countApplicationsBetweenDates(startWeek, today.plusDays(1))).thenReturn(0L);
            when(jobRepository.countApplicationsBetweenDates(eightWeeksAgo, startWeek)).thenReturn(0L);
            when(jobRepository.findMostRecentApplication()).thenReturn(Optional.empty());

            AnalyticsSummaryResponseDTO response = analyticsService.getAnalyticsSummary();

            assertThat(response.totalApplications()).isEqualTo(0L);
            assertThat(response.countByStatus()).isEmpty();
            assertThat(response.appliedThisWeek()).isEqualTo(0L);
            assertThat(response.averageApplicationsPerWeek()).isEqualTo(0.0);
            assertThat(response.daysSinceLastApplication()).isNull();
            verify(jobRepository).countJobsByStatus();
            verify(jobRepository).countApplicationsBetweenDates(startWeek, today.plusDays(1));
            verify(jobRepository).countApplicationsBetweenDates(eightWeeksAgo, startWeek);
            verify(jobRepository).findMostRecentApplication();
        }
    }

    @Nested
    @DisplayName("Get Analytics Detail")
    class GetAnalyticsDetailTests {
        @Test
        @DisplayName("Should return analytics detail")
        void shouldReturnAnalyticsDetail() {
            CompanyStatusCount googleApplied = Mockito.mock(CompanyStatusCount.class);
            CompanyStatusCount googleRejected = Mockito.mock(CompanyStatusCount.class);
            CompanyStatusCount appleApplied = Mockito.mock(CompanyStatusCount.class);
            LocationStatusCount torontoApplied = Mockito.mock(LocationStatusCount.class);
            LocationStatusCount torontoRejected = Mockito.mock(LocationStatusCount.class);
            LocationStatusCount bramptonApplied = Mockito.mock(LocationStatusCount.class);
            ApplicationDateCount april1 = Mockito.mock(ApplicationDateCount.class);
            ApplicationDateCount may3 = Mockito.mock(ApplicationDateCount.class);
            ApplicationDateCount june4 = Mockito.mock(ApplicationDateCount.class);

            when(googleApplied.getCompanyName()).thenReturn("Google");
            when(googleApplied.getStatus()).thenReturn(JobStatus.APPLIED);
            when(googleApplied.getCount()).thenReturn(10L);

            when(googleRejected.getCompanyName()).thenReturn("Google");
            when(googleRejected.getStatus()).thenReturn(JobStatus.REJECTED);
            when(googleRejected.getCount()).thenReturn(2L);

            when(appleApplied.getCompanyName()).thenReturn("Apple");
            when(appleApplied.getStatus()).thenReturn(JobStatus.APPLIED);
            when(appleApplied.getCount()).thenReturn(3L);

            when(torontoApplied.getLocation()).thenReturn("Toronto");
            when(torontoApplied.getStatus()).thenReturn(JobStatus.APPLIED);
            when(torontoApplied.getCount()).thenReturn(5L);

            when(torontoRejected.getLocation()).thenReturn("Toronto");
            when(torontoRejected.getStatus()).thenReturn(JobStatus.REJECTED);
            when(torontoRejected.getCount()).thenReturn(2L);

            when(bramptonApplied.getLocation()).thenReturn("Brampton");
            when(bramptonApplied.getStatus()).thenReturn(JobStatus.APPLIED);
            when(bramptonApplied.getCount()).thenReturn(7L);

            when(april1.getDate()).thenReturn(LocalDate.of(2026, 4, 1));
            when(april1.getCount()).thenReturn(1L);

            when(may3.getDate()).thenReturn(LocalDate.of(2026, 5, 3));
            when(may3.getCount()).thenReturn(2L);

            when(june4.getDate()).thenReturn(LocalDate.of(2026, 6, 4));
            when(june4.getCount()).thenReturn(1L);

            when(jobRepository.countApplicationsByCompanyAndStatus()).thenReturn(List.of(googleApplied, googleRejected, appleApplied));
            when(jobRepository.countApplicationsByLocationAndStatus()).thenReturn(List.of(torontoApplied, torontoRejected, bramptonApplied));
            when(jobRepository.countApplicationsByDate()).thenReturn(List.of(april1, may3, june4));

            AnalyticsDetailResponseDTO response = analyticsService.getAnalyticsDetail();

            assertThat(response).isNotNull();
            assertThat(response.applicationsByCompany()).hasSize(2);
            assertThat(response.applicationsByCompany().get("Google"))
                    .containsEntry(JobStatus.APPLIED, 10L)
                    .containsEntry(JobStatus.REJECTED, 2L);
            assertThat(response.applicationsByCompany().get("Apple"))
                    .containsEntry(JobStatus.APPLIED, 3L);
            assertThat(response.applicationsByLocation()).hasSize(2);
            assertThat(response.applicationsByLocation().get("Toronto"))
                    .containsEntry(JobStatus.APPLIED, 5L)
                    .containsEntry(JobStatus.REJECTED, 2L);
            assertThat(response.applicationsByLocation().get("Brampton"))
                    .containsEntry(JobStatus.APPLIED, 7L);
            assertThat(response.applicationsOverTime()).hasSize(3);
            assertThat(response.applicationsOverTime().getFirst().date()).isEqualTo(LocalDate.of(2026, 4, 1));
            assertThat(response.applicationsOverTime().getFirst().count()).isEqualTo(1L);
            assertThat(response.applicationsOverTime().get(1).date()).isEqualTo(LocalDate.of(2026, 5, 3));
            assertThat(response.applicationsOverTime().get(1).count()).isEqualTo(2L);
            assertThat(response.applicationsOverTime().getLast().date()).isEqualTo(LocalDate.of(2026, 6, 4));
            assertThat(response.applicationsOverTime().getLast().count()).isEqualTo(1L);
            verify(jobRepository).countApplicationsByCompanyAndStatus();
            verify(jobRepository).countApplicationsByLocationAndStatus();
            verify(jobRepository).countApplicationsByDate();
        }

        @Test
        @DisplayName("Should return empty analytics detail")
        void shouldReturnEmptyAnalyticsDetail() {
            when(jobRepository.countApplicationsByCompanyAndStatus()).thenReturn(List.of());
            when(jobRepository.countApplicationsByLocationAndStatus()).thenReturn(List.of());
            when(jobRepository.countApplicationsByDate()).thenReturn(List.of());

            AnalyticsDetailResponseDTO response = analyticsService.getAnalyticsDetail();

            assertThat(response.applicationsByCompany()).isEmpty();
            assertThat(response.applicationsByLocation()).isEmpty();
            assertThat(response.applicationsOverTime()).isEmpty();
            verify(jobRepository).countApplicationsByCompanyAndStatus();
            verify(jobRepository).countApplicationsByLocationAndStatus();
            verify(jobRepository).countApplicationsByDate();
        }
    }
}
