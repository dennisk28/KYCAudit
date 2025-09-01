import React, { useState } from 'react';
import { Table, Button, DatePicker, Select, Space, Tag, Progress, Modal, Form, Input, notification } from 'antd';
import { PlusOutlined, EyeOutlined, ReloadOutlined } from '@ant-design/icons';
import { useQuery, useMutation, useQueryClient } from 'react-query';
import { useNavigate } from 'react-router-dom';
import { batchService } from '../services/api';
import { BatchTask, CreateBatchRequest } from '../types';
import dayjs, { Dayjs } from 'dayjs';

const { RangePicker } = DatePicker;
const { Option } = Select;

const BatchListPage: React.FC = () => {
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [statusFilter, setStatusFilter] = useState<string | undefined>();
  const [dateRange, setDateRange] = useState<[Dayjs, Dayjs] | null>(null);
  const [isCreateModalVisible, setIsCreateModalVisible] = useState(false);
  const [form] = Form.useForm();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: batchData, isLoading } = useQuery(
    ['batches', page, pageSize, statusFilter, dateRange],
    () => {
      const startDate = dateRange?.[0]?.format('YYYY-MM-DD');
      const endDate = dateRange?.[1]?.format('YYYY-MM-DD');
      return batchService.listBatches(page, pageSize, statusFilter, startDate, endDate);
    },
    { keepPreviousData: true }
  );

  const createBatchMutation = useMutation(
    (data: CreateBatchRequest) => batchService.createBatch(data),
    {
      onSuccess: () => {
        notification.success({
          message: 'Success',
          description: 'Batch processing started successfully',
        });
        setIsCreateModalVisible(false);
        form.resetFields();
        queryClient.invalidateQueries('batches');
      },
      onError: (error: any) => {
        notification.error({
          message: 'Error',
          description: error.response?.data?.error || 'Failed to create batch',
        });
      },
    }
  );

  const getStatusColor = (status: string) => {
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
      title: 'Batch Name',
      dataIndex: 'batchName',
      key: 'batchName',
      render: (text: string, record: BatchTask) => (
        <Button type="link" onClick={() => navigate(`/batch/${record.batchId}`)}>
          {text}
        </Button>
      ),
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
      title: 'Progress',
      key: 'progress',
      render: (record: BatchTask) => (
        <Progress 
          percent={getProgress(record)} 
          size="small"
          status={record.status === 'FAILED' ? 'exception' : undefined}
        />
      ),
    },
    {
      title: 'Scan Date Range',
      key: 'scanDateRange',
      render: (record: BatchTask) => (
        <span>
          {record.scanDateRange.startDate} ~ {record.scanDateRange.endDate}
        </span>
      ),
    },
    {
      title: 'Total KYC',
      dataIndex: ['statistics', 'totalKycChecked'],
      key: 'totalKyc',
    },
    {
      title: 'Suspicious',
      dataIndex: ['statistics', 'suspiciousCount'],
      key: 'suspicious',
      render: (count: number) => (
        <Tag color={count > 0 ? 'red' : 'green'}>{count}</Tag>
      ),
    },
    {
      title: 'Start Time',
      dataIndex: 'startTime',
      key: 'startTime',
      render: (time: string) => time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-',
    },
    {
      title: 'Duration',
      key: 'duration',
      render: (record: BatchTask) => {
        if (!record.startTime) return '-';
        if (!record.endTime) return 'Running...';
        const duration = dayjs(record.endTime).diff(dayjs(record.startTime), 'minute');
        return `${duration} min`;
      },
    },
    {
      title: 'Actions',
      key: 'actions',
      render: (record: BatchTask) => (
        <Space>
          <Button 
            type="primary" 
            icon={<EyeOutlined />} 
            size="small"
            onClick={() => navigate(`/batch/${record.batchId}`)}
          >
            View Details
          </Button>
        </Space>
      ),
    },
  ];

  const handleCreateBatch = (values: any) => {
    const request: CreateBatchRequest = {
      batchName: values.batchName,
      startDate: values.dateRange[0].format('YYYY-MM-DD'),
      endDate: values.dateRange[1].format('YYYY-MM-DD'),
      similarityThreshold: values.similarityThreshold || 0.7,
      photoComparisonService: values.photoComparisonService || 'aws',
    };
    createBatchMutation.mutate(request);
  };

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Space wrap>
          <Button 
            type="primary" 
            icon={<PlusOutlined />}
            onClick={() => setIsCreateModalVisible(true)}
          >
            Create New Batch
          </Button>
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
            <Option value="PENDING">Pending</Option>
            <Option value="RUNNING">Running</Option>
            <Option value="COMPLETED">Completed</Option>
            <Option value="FAILED">Failed</Option>
          </Select>
          <Button icon={<ReloadOutlined />} onClick={() => queryClient.invalidateQueries('batches')}>
            Refresh
          </Button>
        </Space>
      </div>

      <Table
        columns={columns}
        dataSource={batchData?.content || []}
        rowKey="batchId"
        loading={isLoading}
        pagination={{
          current: page + 1,
          pageSize: pageSize,
          total: batchData?.totalElements || 0,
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

      <Modal
        title="Create New Batch Processing Task"
        open={isCreateModalVisible}
        onCancel={() => {
          setIsCreateModalVisible(false);
          form.resetFields();
        }}
        onOk={() => form.submit()}
        confirmLoading={createBatchMutation.isLoading}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleCreateBatch}
        >
          <Form.Item
            name="batchName"
            label="Batch Name"
            rules={[{ required: true, message: 'Please enter batch name' }]}
          >
            <Input placeholder="Enter batch name" />
          </Form.Item>
          
          <Form.Item
            name="dateRange"
            label="KYC Scan Date Range"
            rules={[{ required: true, message: 'Please select date range' }]}
          >
            <RangePicker style={{ width: '100%' }} />
          </Form.Item>
          
          <Form.Item
            name="similarityThreshold"
            label="Similarity Threshold"
            initialValue={0.7}
          >
            <Input 
              type="number" 
              min={0} 
              max={1} 
              step={0.1} 
              placeholder="0.7"
            />
          </Form.Item>
          
          <Form.Item
            name="photoComparisonService"
            label="Photo Comparison Service"
            initialValue="aws"
          >
            <Select>
              <Option value="aws">AWS Rekognition</Option>
              <Option value="google">Google Cloud Vision</Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default BatchListPage;