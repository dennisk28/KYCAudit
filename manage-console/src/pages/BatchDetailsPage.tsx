import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Card, Descriptions, Table, Tag, Button, Space, DatePicker, Select, Progress, Statistic, Row, Col } from 'antd';
import { ArrowLeftOutlined, EyeOutlined } from '@ant-design/icons';
import { useQuery } from 'react-query';
import { batchService } from '../services/api';
import { BatchTask, KycAuditResult } from '../types';
import dayjs, { Dayjs } from 'dayjs';

const { RangePicker } = DatePicker;
const { Option } = Select;

const BatchDetailsPage: React.FC = () => {
  const { batchId } = useParams<{ batchId: string }>();
  const navigate = useNavigate();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [statusFilter, setStatusFilter] = useState<string | undefined>();
  const [dateRange, setDateRange] = useState<[Dayjs, Dayjs] | null>(null);

  const { data: batchDetails, isLoading: batchLoading } = useQuery(
    ['batch', batchId],
    () => batchService.getBatch(batchId!),
    { enabled: !!batchId }
  );

  const { data: resultsData, isLoading: resultsLoading } = useQuery(
    ['batchResults', batchId, page, pageSize, statusFilter, dateRange],
    () => {
      const startDate = dateRange?.[0]?.format('YYYY-MM-DD');
      const endDate = dateRange?.[1]?.format('YYYY-MM-DD');
      return batchService.getBatchResults(batchId!, page, pageSize, statusFilter, startDate, endDate);
    },
    { 
      enabled: !!batchId,
      keepPreviousData: true 
    }
  );

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'NORMAL': return 'green';
      case 'SUSPICIOUS': return 'red';
      default: return 'default';
    }
  };

  const getBatchStatusColor = (status: string) => {
    switch (status) {
      case 'COMPLETED': return 'green';
      case 'RUNNING': return 'blue';
      case 'PENDING': return 'orange';
      case 'FAILED': return 'red';
      default: return 'default';
    }
  };

  const getProgress = (batch: BatchTask) => {
    if (batch.status === 'COMPLETED') return 100;
    if (batch.status === 'FAILED') return 0;
    if (batch.statistics.totalKycChecked === 0) return 0;
    return Math.round((batch.statistics.processedCount / batch.statistics.totalKycChecked) * 100);
  };

  const columns = [
    {
      title: 'KYC ID',
      dataIndex: 'kycId',
      key: 'kycId',
    },
    {
      title: 'Applicant Name',
      dataIndex: 'applicantName',
      key: 'applicantName',
    },
    {
      title: 'Application Date',
      dataIndex: 'applicationDate',
      key: 'applicationDate',
      render: (date: string) => dayjs(date).format('YYYY-MM-DD'),
    },
    {
      title: 'Status',
      dataIndex: 'status',
      key: 'status',
      render: (status: string) => (
        <Tag color={getStatusColor(status)}>{status}</Tag>
      ),
    },
    {
      title: 'Historical Records',
      key: 'historicalCount',
      render: (record: KycAuditResult) => record.historicalComparisons?.length || 0,
    },
    {
      title: 'Suspicious Comparisons',
      key: 'suspiciousCount',
      render: (record: KycAuditResult) => {
        if (!batchDetails) return 0;
        const threshold = batchDetails.configuration.similarityThreshold;
        let suspiciousCount = 0;
        
        record.historicalComparisons?.forEach(comparison => {
          comparison.similarities?.forEach(similarity => {
            if (similarity.similarityScore < threshold) {
              suspiciousCount++;
            }
          });
        });
        
        return <Tag color={suspiciousCount > 0 ? 'red' : 'green'}>{suspiciousCount}</Tag>;
      },
    },
    {
      title: 'Actions',
      key: 'actions',
      render: (record: KycAuditResult) => (
        <Button 
          type="primary" 
          icon={<EyeOutlined />} 
          size="small"
          onClick={() => navigate(`/audit/${record.auditId}`)}
        >
          View Comparison
        </Button>
      ),
    },
  ];

  if (batchLoading) {
    return <div>Loading batch details...</div>;
  }

  if (!batchDetails) {
    return <div>Batch not found</div>;
  }

  return (
    <div>
      <div style={{ marginBottom: 24 }}>
        <Button 
          icon={<ArrowLeftOutlined />} 
          onClick={() => navigate('/')}
          style={{ marginBottom: 16 }}
        >
          Back to Batch List
        </Button>
        
        <Card title={`Batch Details: ${batchDetails.batchName}`}>
          <Row gutter={16} style={{ marginBottom: 24 }}>
            <Col span={6}>
              <Statistic 
                title="Status" 
                value={batchDetails.status}
                valueStyle={{ color: getBatchStatusColor(batchDetails.status) === 'green' ? '#3f8600' : 
                            getBatchStatusColor(batchDetails.status) === 'blue' ? '#1890ff' :
                            getBatchStatusColor(batchDetails.status) === 'red' ? '#cf1322' : '#d48806' }}
              />
            </Col>
            <Col span={6}>
              <Statistic title="Total KYC Checked" value={batchDetails.statistics.totalKycChecked} />
            </Col>
            <Col span={6}>
              <Statistic 
                title="Suspicious Count" 
                value={batchDetails.statistics.suspiciousCount}
                valueStyle={{ color: batchDetails.statistics.suspiciousCount > 0 ? '#cf1322' : '#3f8600' }}
              />
            </Col>
            <Col span={6}>
              <Statistic title="Processed" value={batchDetails.statistics.processedCount} />
            </Col>
          </Row>

          {batchDetails.status === 'RUNNING' && (
            <div style={{ marginBottom: 16 }}>
              <Progress 
                percent={getProgress(batchDetails)} 
                status="active"
                format={(percent) => `${percent}% (${batchDetails.statistics.processedCount}/${batchDetails.statistics.totalKycChecked})`}
              />
            </div>
          )}

          <Descriptions bordered column={2}>
            <Descriptions.Item label="Batch ID">{batchDetails.batchId}</Descriptions.Item>
            <Descriptions.Item label="Scan Date Range">
              {batchDetails.scanDateRange.startDate} ~ {batchDetails.scanDateRange.endDate}
            </Descriptions.Item>
            <Descriptions.Item label="Similarity Threshold">
              {batchDetails.configuration.similarityThreshold}
            </Descriptions.Item>
            <Descriptions.Item label="Comparison Service">
              {batchDetails.configuration.photoComparisonService}
            </Descriptions.Item>
            <Descriptions.Item label="Start Time">
              {batchDetails.startTime ? dayjs(batchDetails.startTime).format('YYYY-MM-DD HH:mm:ss') : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="End Time">
              {batchDetails.endTime ? dayjs(batchDetails.endTime).format('YYYY-MM-DD HH:mm:ss') : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="Duration" span={2}>
              {batchDetails.startTime && batchDetails.endTime
                ? `${dayjs(batchDetails.endTime).diff(dayjs(batchDetails.startTime), 'minute')} minutes`
                : batchDetails.startTime ? 'Running...' : '-'
              }
            </Descriptions.Item>
          </Descriptions>
        </Card>
      </div>

      <Card title="KYC Audit Results">
        <div style={{ marginBottom: 16 }}>
          <Space wrap>
            <RangePicker
              placeholder={['Start Date', 'End Date']}
              onChange={(dates) => setDateRange(dates as [Dayjs, Dayjs] | null)}
              value={dateRange}
            />
            <Select
              placeholder="Filter by Status"
              style={{ width: 150 }}
              allowClear
              onChange={setStatusFilter}
              value={statusFilter}
            >
              <Option value="NORMAL">Normal</Option>
              <Option value="SUSPICIOUS">Suspicious</Option>
            </Select>
          </Space>
        </div>

        <Table
          columns={columns}
          dataSource={resultsData?.content || []}
          rowKey="auditId"
          loading={resultsLoading}
          pagination={{
            current: page + 1,
            pageSize: pageSize,
            total: resultsData?.totalElements || 0,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (total, range) => `${range[0]}-${range[1]} of ${total} items`,
            onChange: (newPage, newPageSize) => {
              setPage(newPage - 1);
              setPageSize(newPageSize || 10);
            },
            onShowSizeChange: (current, size) => {
              setPageSize(size);
              setPage(0);
            },
          }}
        />
      </Card>
    </div>
  );
};

export default BatchDetailsPage;