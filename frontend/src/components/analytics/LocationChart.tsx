import type { JobStatus } from '@/types/jobs';
import {
  ChartContainer,
  ChartLegend,
  ChartLegendContent,
  ChartTooltip,
  ChartTooltipContent,
  type ChartConfig,
} from '@/components/ui/chart';
import { Bar, BarChart, CartesianGrid, XAxis, YAxis } from 'recharts';

interface LocationChartProps {
  applicationsByLocation: Record<string, Partial<Record<JobStatus, number>>>;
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

export const LocationChart = ({
  applicationsByLocation,
}: LocationChartProps) => {
  const data = Object.entries(applicationsByLocation)
    .map(([location, statuses]) => ({
      location,
      APPLIED: statuses.APPLIED ?? 0,
      INTERVIEWING: statuses.INTERVIEWING ?? 0,
      OFFERED: statuses.OFFERED ?? 0,
      ACCEPTED: statuses.ACCEPTED ?? 0,
      REJECTED: statuses.REJECTED ?? 0,
    }))
    .sort((a, b) => {
      const totalA =
        a.APPLIED + a.INTERVIEWING + a.OFFERED + a.ACCEPTED + a.REJECTED;

      const totalB =
        b.APPLIED + b.INTERVIEWING + b.OFFERED + b.ACCEPTED + b.REJECTED;

      return totalB - totalA;
    })
    .slice(0, 5);

  return (
    <div className="rounded-xl border bg-card text-card-foreground shadow-sm p-6">
      <p className="text-sm font-medium text-muted-foreground">
        Applications by Location
      </p>
      {data.length === 0 ? (
        <p className="mt-4 text-sm text-muted-foreground">
          No applications yet
        </p>
      ) : (
        <ChartContainer config={chartConfig} className="mt-4 h-[220px] w-full">
          <BarChart
            data={data}
            layout="vertical"
            margin={{
              top: 10,
              right: 10,
              left: 10,
              bottom: 0,
            }}
          >
            <CartesianGrid horizontal={false} />
            <XAxis
              type="number"
              allowDecimals={false}
              tickLine={false}
              axisLine={false}
            />
            <YAxis
              dataKey="location"
              type="category"
              tickLine={false}
              axisLine={false}
              width={150}
              interval={0}
            />
            <ChartTooltip cursor={false} content={<ChartTooltipContent />} />
            <ChartLegend content={<ChartLegendContent />} />
            <Bar
              dataKey="APPLIED"
              stackId="status"
              fill="var(--color-APPLIED)"
            />
            <Bar
              dataKey="INTERVIEWING"
              stackId="status"
              fill="var(--color-INTERVIEWING)"
            />
            <Bar
              dataKey="OFFERED"
              stackId="status"
              fill="var(--color-OFFERED)"
            />
            <Bar
              dataKey="ACCEPTED"
              stackId="status"
              fill="var(--color-ACCEPTED)"
            />
            <Bar
              dataKey="REJECTED"
              stackId="status"
              fill="var(--color-REJECTED)"
              radius={[0, 4, 4, 0]}
            />
          </BarChart>
        </ChartContainer>
      )}
    </div>
  );
};
