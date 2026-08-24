import api from './api';
import type {
  AnalyticsDetailResponse,
  AnalyticsSummaryResponse,
} from '@/types';

export const getAnalyticsSummary =
  async (): Promise<AnalyticsSummaryResponse> => {
    const response =
      await api.get<AnalyticsSummaryResponse>('/analytics/summary');
    return response.data;
  };

export const getAnalyticsDetail =
  async (): Promise<AnalyticsDetailResponse> => {
    const response =
      await api.get<AnalyticsDetailResponse>('/analytics/detail');
    return response.data;
  };
