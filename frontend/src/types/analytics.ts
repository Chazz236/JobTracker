import type { JobStatus } from './jobs';

export interface AnalyticsSummaryResponse {
  totalApplications: number;
  countByStatus: Partial<Record<JobStatus, number>>;
  appliedThisWeek: number;
  averageApplicationsPerWeek: number;
  daysSinceLastApplication: number | null;
}

export interface DateCount {
  date: string;
  count: number;
}

export interface AnalyticsDetailResponse {
  applicationsByCompany: Record<string, Partial<Record<JobStatus, number>>>;
  applicationsByLocation: Record<string, Partial<Record<JobStatus, number>>>;
  applicationsOverTime: DateCount[];
}
