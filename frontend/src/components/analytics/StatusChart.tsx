import type { JobStatus } from '@/types/jobs';
import {
  ChartContainer,
  ChartLegend,
  ChartLegendContent,
  ChartTooltip,
  ChartTooltipContent,
  type ChartConfig,
} from '@/components/ui/chart';
import { Pie, PieChart } from 'recharts';

interface StatusChartProps {
  countByStatus: Partial<Record<JobStatus, number>>;
  totalApplications: number;
}

const chartConfig = {
  APPLIED: {
    label: 'Applied',
    color: '#3B82F6',
  },
  INTERVIEWING: {
    label: 'Interviewing',
    color: '#F59E0B',
  },
  OFFERED: {
    label: 'Offered',
    color: '#8B5CF6',
  },
  ACCEPTED: {
    label: 'Accepted',
    color: '#22C55E',
  },
  REJECTED: {
    label: 'Rejected',
    color: '#EF4444',
  },
} satisfies ChartConfig;

export const StatusChart = ({
  countByStatus,
  totalApplications,
}: StatusChartProps) => {
  const data = Object.entries(countByStatus).map(([status, count]) => ({
    status: status as JobStatus,
    count: count ?? 0,
    fill: chartConfig[status as JobStatus].color,
  }));

  return (
    <div className="rounded-xl border bg-card text-card-foreground shadow-sm p-6">
      <p className="text-sm font-medium text-muted-foreground">
        Applications by Status
      </p>
      {data.length === 0 ? (
        <p className="mt-4 text-sm text-muted-foreground">
          No applications yet
        </p>
      ) : (
        <ChartContainer
          config={chartConfig}
          className="mx-auto mt-4 max-h-[220px] w-full"
        >
          <PieChart>
            <ChartTooltip
              cursor={false}
              content={<ChartTooltipContent hideLabel />}
            />
            <Pie
              data={data}
              dataKey="count"
              nameKey="status"
              innerRadius={60}
            />
            <text x="50%" y="45%" textAnchor="middle" dominantBaseline="middle">
              <tspan
                x="50%"
                dy="-8"
                className="fill-foreground text-2xl font-bold"
              >
                {totalApplications}
              </tspan>
              <tspan x="50%" dy="20" className="fill-muted-foreground text-xs">
                Applications
              </tspan>
            </text>
            <ChartLegend content={<ChartLegendContent nameKey="status" />} />
          </PieChart>
        </ChartContainer>
      )}
    </div>
  );
};
