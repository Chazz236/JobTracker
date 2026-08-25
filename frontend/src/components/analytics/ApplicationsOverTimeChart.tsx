import {
  ChartContainer,
  ChartTooltip,
  ChartTooltipContent,
  type ChartConfig,
} from '@/components/ui/chart';
import { CartesianGrid, Line, LineChart, XAxis, YAxis } from 'recharts';
import type { DateCount } from '@/types/analytics';

interface ApplicationsOverTimeChartProps {
  applicationsOverTime: DateCount[];
}

const chartConfig = {
  count: {
    label: 'Applications',
    color: '#3B82F6',
  },
} satisfies ChartConfig;

export const ApplicationsOverTimeChart = ({
  applicationsOverTime,
}: ApplicationsOverTimeChartProps) => {
  const firstDate = applicationsOverTime[0]?.date;
  const lastDate = applicationsOverTime[applicationsOverTime.length - 1]?.date;

  const rangeInDays =
    firstDate && lastDate
      ? (new Date(`${lastDate}T00:00:00`).getTime() -
          new Date(`${firstDate}T00:00:00`).getTime()) /
        (1000 * 60 * 60 * 24)
      : 0;

  return (
    <div className="rounded-xl border bg-card text-card-foreground shadow-sm p-6">
      <p className="text-sm font-medium text-muted-foreground">
        Applications Over Time
      </p>
      {applicationsOverTime.length === 0 ? (
        <p className="mt-4 text-sm text-muted-foreground">
          No applications yet
        </p>
      ) : (
        <ChartContainer config={chartConfig} className="mt-2 h-[220px] w-full">
          <LineChart
            data={applicationsOverTime}
            margin={{ top: 10, right: 10, left: 0, bottom: 0 }}
          >
            <CartesianGrid vertical={false} />
            <XAxis
              dataKey="date"
              tickLine={false}
              axisLine={false}
              tickMargin={8}
              minTickGap={50}
              interval="preserveStartEnd"
              tickFormatter={(value) => {
                const date = new Date(`${value}T00:00:00`);

                return date.toLocaleDateString('en-US', {
                  month: 'short',
                  day: 'numeric',
                  ...(rangeInDays > 365 && { year: 'numeric' }),
                });
              }}
            />
            <YAxis
              allowDecimals={false}
              tickLine={false}
              axisLine={false}
              width={30}
            />
            <ChartTooltip cursor={false} content={<ChartTooltipContent />} />
            <Line
              type="monotone"
              dataKey="count"
              stroke="var(--color-count)"
              strokeWidth={2}
              dot={false}
            />
          </LineChart>
        </ChartContainer>
      )}
    </div>
  );
};
