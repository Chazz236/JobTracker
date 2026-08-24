import { useAnalyticsSummary, useAnalyticsDetail } from '@/hooks/useAnalytics';
import { StatCard } from '@/components/analytics/StatCard';
import { StatusChart } from '@/components/analytics/StatusChart';
import { ApplicationsOverTimeChart } from '@/components/analytics/ApplicationsOverTimeChart';
import { LocationChart } from '@/components/analytics/LocationChart';
import { CompanyChart } from '@/components/analytics/CompanyChart';

const Analytics = () => {
  const { summary, isPending: isSummaryLoading } = useAnalyticsSummary();

  const { detail, isPending: isDetailLoading } = useAnalyticsDetail();

  const isLoading = isSummaryLoading || isDetailLoading;

  const companies = detail ? Object.entries(detail.applicationsByCompany) : [];

  const uniqueCompanies = companies.length;

  const uniqueLocations = detail
    ? Object.keys(detail.applicationsByLocation).length
    : 0;

  const totalApplications = summary?.totalApplications ?? 0;

  const averageApplicationsPerCompany =
    uniqueCompanies === 0 ? 0 : totalApplications / uniqueCompanies;

  const top10Applications = companies
    .map(([, statuses]) =>
      Object.values(statuses).reduce((total, count) => total + (count ?? 0), 0)
    )
    .sort((a, b) => b - a)
    .slice(0, 10)
    .reduce((total, count) => total + count, 0);

  const top10CompanyShare =
    totalApplications === 0 ? 0 : (top10Applications / totalApplications) * 100;

  return (
    <div className="flex flex-col gap-4 md:gap-6">
      {isLoading ? (
        <div className="rounded-xl border bg-card p-6 shadow-sm">
          <p className="text-sm text-muted-foreground">Loading analytics...</p>
        </div>
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <StatCard
              title="Unique Companies"
              value={uniqueCompanies}
              description="companies you've applied to"
            />
            <StatCard
              title="Unique Locations"
              value={uniqueLocations}
              description="locations you've applied to"
            />
            <StatCard
              title="Applications per Company"
              value={averageApplicationsPerCompany.toFixed(1)}
              description="applications per company"
            />
            <StatCard
              title="Applications from Top 10 Companies"
              value={`${top10CompanyShare.toFixed(0)}%`}
              description="of all applications"
            />
          </div>
          <div className="grid grid-cols-12 gap-4">
            {detail && (
              <div className="col-span-12 lg:col-span-8">
                <ApplicationsOverTimeChart
                  applicationsOverTime={detail.applicationsOverTime}
                />
              </div>
            )}
            {summary && (
              <div className="col-span-12 lg:col-span-4">
                <StatusChart
                  countByStatus={summary.countByStatus}
                  totalApplications={summary.totalApplications}
                />
              </div>
            )}
            {detail && (
              <div className="col-span-12 lg:col-span-6">
                <LocationChart
                  applicationsByLocation={detail.applicationsByLocation}
                />
              </div>
            )}
            {detail && (
              <div className="col-span-12 lg:col-span-6">
                <CompanyChart
                  applicationsByCompany={detail.applicationsByCompany}
                />
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
};

export default Analytics;
