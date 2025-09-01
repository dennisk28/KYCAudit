import axios from 'axios';
import { BatchTask, KycAuditResult, CreateBatchRequest, SchedulerConfig, PageResponse } from '../types';

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
});

export const batchService = {
  createBatch: async (request: CreateBatchRequest) => {
    const response = await api.post('/batch/create', request);
    return response.data;
  },

  listBatches: async (page = 0, size = 10, status?: string, startDate?: string, endDate?: string): Promise<PageResponse<BatchTask>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (status) params.append('status', status);
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);
    
    const response = await api.get(`/batch/list?${params.toString()}`);
    return response.data;
  },

  getBatch: async (batchId: string): Promise<BatchTask> => {
    const response = await api.get(`/batch/${batchId}`);
    return response.data;
  },

  startBatch: async (batchId: string) => {
    const response = await api.post(`/batch/${batchId}/start`);
    return response.data;
  },

  getBatchResults: async (batchId: string, page = 0, size = 10, status?: string, startDate?: string, endDate?: string): Promise<PageResponse<KycAuditResult>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (status) params.append('status', status);
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);
    
    const response = await api.get(`/batch/${batchId}/results?${params.toString()}`);
    return response.data;
  },
};

export const auditService = {
  getAuditResult: async (auditId: string): Promise<KycAuditResult> => {
    const response = await api.get(`/audit/${auditId}`);
    return response.data;
  },
};

export const schedulerService = {
  updateConfig: async (config: SchedulerConfig) => {
    const response = await api.post('/schedule/config', config);
    return response.data;
  },

  getConfig: async (): Promise<SchedulerConfig> => {
    const response = await api.get('/schedule/config');
    return response.data;
  },
};