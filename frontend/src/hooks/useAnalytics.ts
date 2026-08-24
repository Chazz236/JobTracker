import { useQuery } from '@tanstack/react-query';
import {
  getAnalyticsSummary,
  getAnalyticsDetail,
} from '@/services/analyticsService';

export const useAnalyticsSummary = () => {
  const {
    data: summary,
    isPending,
    error,
  } = useQuery({
    queryKey: ['analytics', 'summary'],
    queryFn: getAnalyticsSummary,
  });

  return {
    summary,
    isPending,
    error,
  };
};

export const useAnalyticsDetail = () => {
  const {
    data: detail,
    isPending,
    error,
  } = useQuery({
    queryKey: ['analytics', 'detail'],
    queryFn: getAnalyticsDetail,
  });

  return {
    detail,
    isPending,
    error,
  };
};
