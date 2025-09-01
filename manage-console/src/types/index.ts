export interface BatchTask {
  batchId: string;
  batchName: string;
  startTime: string;
  endTime?: string;
  scanDateRange: {
    startDate: string;
    endDate: string;
  };
  status: 'PENDING' | 'RUNNING' | 'COMPLETED' | 'FAILED';
  configuration: {
    similarityThreshold: number;
    photoComparisonService: string;
  };
  statistics: {
    totalKycChecked: number;
    suspiciousCount: number;
    processedCount: number;
  };
  createdAt: string;
  updatedAt: string;
}

export interface KycAuditResult {
  auditId: string;
  batchId: string;
  kycId: string;
  applicantName: string;
  applicationDate: string;
  currentPhotos: string[];
  historicalComparisons: HistoricalComparison[];
  status: 'NORMAL' | 'SUSPICIOUS';
  createdAt: string;
}

export interface HistoricalComparison {
  historicalKycId: string;
  historicalDate: string;
  historicalPhotos: string[];
  similarities: SimilarityResult[];
}

export interface SimilarityResult {
  currentPhotoIndex: number;
  historicalPhotoIndex: number;
  similarityScore: number;
}

export interface CreateBatchRequest {
  batchName: string;
  startDate: string;
  endDate: string;
  similarityThreshold?: number;
  photoComparisonService?: string;
}

export interface SchedulerConfig {
  id?: string;
  cronExpression: string;
  scanDateRangeType: string;
  scanDaysBefore: number;
  similarityThreshold: number;
  photoComparisonService: string;
  enabled: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface PageResponse<T> {
  content: T[];
  pageable: {
    pageNumber: number;
    pageSize: number;
  };
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}