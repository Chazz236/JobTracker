import type { JobResponse, JobStatus } from '../types';
import { JobTable } from '@/components/jobs/JobTable';
import { StatCard } from '@/components/analytics/StatCard';
import { useAnalyticsSummary } from '@/hooks/useAnalytics';
import { TrendingUp, TrendingDown } from 'lucide-react';

interface DashboardProps {
  jobs: JobResponse[];
  onEdit: (job: JobResponse) => void;
  onDelete: (id: number) => void;
}

const statusPriority: Record<JobStatus, number> = {
  OFFERED: 1,
  INTERVIEWING: 2,
  APPLIED: 3,
  ACCEPTED: 4,
  REJECTED: 5,
};

const Dashboard = ({ jobs, onEdit, onDelete }: DashboardProps) => {
  const { summary, isPending: isSummaryLoading } = useAnalyticsSummary();

  const appliedThisWeek = summary?.appliedThisWeek ?? 0;
  const averageApplicationsPerWeek = summary?.averageApplicationsPerWeek ?? 0;

  const weeklyAverageChange =
    averageApplicationsPerWeek === 0
      ? appliedThisWeek > 0
        ? 100
        : 0
      : ((appliedThisWeek - averageApplicationsPerWeek) /
        averageApplicationsPerWeek) *
      100;

  const jobsToWatch = [...jobs]
    .filter((job) => {
      if (job.status === 'ACCEPTED' || job.status === 'REJECTED') {
        return false;
      }
      if (job.status === 'OFFERED') {
        const appliedDate = new Date(job.appliedDate);
        const fourteenDaysAgo = new Date(Date.now() - 14 * 24 * 60 * 60 * 1000);
        return appliedDate >= fourteenDaysAgo;
      }
      return true;
    })
    .sort((a, b) => {
      const statusDifference =
        statusPriority[a.status] - statusPriority[b.status];

      if (statusDifference !== 0) {
        return statusDifference;
      }

      return (
        new Date(b.appliedDate).getTime() - new Date(a.appliedDate).getTime()
      );
    })
    .slice(0, 9);

  return (
    <div className="flex flex-col gap-4 md:gap-6">
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          title="Total Applications"
          value={isSummaryLoading ? '...' : (summary?.totalApplications ?? 0)}
        />
        <StatCard
          title="Applied This Week"
          value={isSummaryLoading ? '...' : appliedThisWeek}
          valueClassName="text-slate-600"
          description={
            !isSummaryLoading && summary?.averageApplicationsPerWeek != null ? (
              <span
                className={`flex items-center gap-1 ${weeklyAverageChange >= 0 ? 'text-green-600' : 'text-red-600'
                  }`}
              >
                {weeklyAverageChange >= 0 ? (
                  <TrendingUp className="h-4 w-4" />
                ) : (
                  <TrendingDown className="h-4 w-4" />
                )}
                {Math.abs(weeklyAverageChange).toFixed(1)}% vs 8-week average
              </span>
            ) : undefined
          }
        />
        <StatCard
          title="Days Since Last Application"
          value={
            isSummaryLoading
              ? '...'
              : (summary?.daysSinceLastApplication ?? '-')
          }
          valueClassName="text-yellow-400"
        />
        <StatCard
          title="Accepted"
          value={
            isSummaryLoading ? '...' : (summary?.countByStatus.ACCEPTED ?? 0)
          }
          valueClassName="text-emerald-600"
        />
      </div>
      <div className="rounded-xl border bg-card p-6 text-card-foreground shadow-sm">
        <JobTable
          jobs={jobsToWatch}
          onDelete={onDelete}
          onEdit={onEdit}
          showTableControls={false}
        />
      </div>
    </div>
  );
};

export default Dashboard;
