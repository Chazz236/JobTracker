import type { ReactNode } from 'react';

interface StatCardProps {
  title: string;
  value: string | number;
  description?: ReactNode;
  valueClassName?: string;
}

export const StatCard = ({
  title,
  value,
  description,
  valueClassName = '',
}: StatCardProps) => {
  return (
    <div className="rounded-xl border bg-card p-4 shadow-sm">
      <p className="text-sm font-medium text-muted-foreground">{title}</p>
      <h3 className={`mt-1 text-2xl font-bold ${valueClassName}`}>{value}</h3>
      {description && (
        <div className="mt-2 text-sm text-muted-foreground">{description}</div>
      )}
    </div>
  );
};
