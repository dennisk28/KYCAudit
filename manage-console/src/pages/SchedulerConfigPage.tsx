import React, { useState, useEffect } from 'react';
import { Card, Form, Input, Switch, Button, Select, notification, Divider, Alert, Row, Col, Statistic } from 'antd';
import { SaveOutlined, InfoCircleOutlined } from '@ant-design/icons';
import { useQuery, useMutation, useQueryClient } from 'react-query';
import { schedulerService } from '../services/api';
import { SchedulerConfig } from '../types';

const { Option } = Select;

const SchedulerConfigPage: React.FC = () => {
  const [form] = Form.useForm();
  const [enabled, setEnabled] = useState(true);
  const queryClient = useQueryClient();

  const { data: config, isLoading } = useQuery(
    'schedulerConfig',
    schedulerService.getConfig,
    {
      onSuccess: (data) => {
        form.setFieldsValue(data);
        setEnabled(data.enabled);
      },
    }
  );

  const updateConfigMutation = useMutation(
    (data: SchedulerConfig) => schedulerService.updateConfig(data),
    {
      onSuccess: () => {
        notification.success({
          message: 'Success',
          description: 'Scheduler configuration updated successfully',
        });
        queryClient.invalidateQueries('schedulerConfig');
      },
      onError: (error: any) => {
        notification.error({
          message: 'Error',
          description: error.response?.data?.error || 'Failed to update configuration',
        });
      },
    }
  );

  const handleSubmit = (values: any) => {
    const configData: SchedulerConfig = {
      cronExpression: values.cronExpression,
      scanDateRangeType: values.scanDateRangeType,
      scanDaysBefore: values.scanDaysBefore,
      similarityThreshold: values.similarityThreshold,
      photoComparisonService: values.photoComparisonService,
      enabled: values.enabled,
    };
    updateConfigMutation.mutate(configData);
  };

  const cronExamples = [
    { label: 'Every day at 2:00 AM', value: '0 0 2 * * ?' },
    { label: 'Every Monday at 9:00 AM', value: '0 0 9 ? * MON' },
    { label: 'Every hour', value: '0 0 * * * ?' },
    { label: 'Every 30 minutes', value: '0 */30 * * * ?' },
    { label: 'Every weekday at 8:00 AM', value: '0 0 8 ? * MON-FRI' },
  ];

  const parseCronDescription = (cron: string) => {
    const examples = cronExamples.find(ex => ex.value === cron);
    return examples ? examples.label : 'Custom schedule';
  };

  if (isLoading) {
    return <div>Loading configuration...</div>;
  }

  return (
    <div>
  <Card title={<><InfoCircleOutlined style={{ marginRight: 8 }} />Scheduler Configuration</>}>
        <Alert
          message="Automated Batch Processing"
          description="Configure the system to automatically run KYC audit batch processing tasks based on a schedule. When enabled, the system will scan recent KYC requests and compare them against historical records."
          type="info"
          style={{ marginBottom: 24 }}
          showIcon
        />

        <Row gutter={16} style={{ marginBottom: 24 }}>
          <Col span={6}>
            <Statistic
              title="Current Status"
              value={enabled ? 'Enabled' : 'Disabled'}
              valueStyle={{ color: enabled ? '#3f8600' : '#cf1322' }}
            />
          </Col>
          <Col span={6}>
            <Statistic
              title="Similarity Threshold"
              value={config?.similarityThreshold || 0.7}
              precision={2}
              suffix="%"
            />
          </Col>
          <Col span={6}>
            <Statistic
              title="Scan Range"
              value={config?.scanDaysBefore || 7}
              suffix="days"
            />
          </Col>
          <Col span={6}>
            <Statistic
              title="Service"
              value={config?.photoComparisonService || 'AWS'}
            />
          </Col>
        </Row>

        <Divider />

        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
          initialValues={{
            enabled: true,
            scanDateRangeType: 'DAYS_BEFORE',
            scanDaysBefore: 7,
            similarityThreshold: 0.7,
            photoComparisonService: 'aws',
            cronExpression: '0 0 2 * * ?',
          }}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="enabled"
                label="Enable Scheduled Processing"
                valuePropName="checked"
              >
                <Switch
                  onChange={setEnabled}
                  checkedChildren="ON"
                  unCheckedChildren="OFF"
                />
              </Form.Item>

              <Form.Item
                name="cronExpression"
                label="Schedule (Cron Expression)"
                rules={[
                  { required: enabled, message: 'Please enter a cron expression' },
                ]}
                extra={
                  <div>
                    <div>Quick examples:</div>
                    {cronExamples.map((example, index) => (
                      <div key={index} style={{ fontSize: '12px', color: '#666' }}>
                        • <code>{example.value}</code> - {example.label}
                      </div>
                    ))}
                  </div>
                }
              >
                <Input
                  placeholder="0 0 2 * * ? (Daily at 2:00 AM)"
                  disabled={!enabled}
                />
              </Form.Item>

              <Form.Item
                name="scanDateRangeType"
                label="Scan Range Type"
                rules={[{ required: true, message: 'Please select scan range type' }]}
              >
                <Select disabled={!enabled}>
                  <Option value="DAYS_BEFORE">Days Before</Option>
                  <Option value="FIXED_RANGE">Fixed Range</Option>
                </Select>
              </Form.Item>

              <Form.Item
                name="scanDaysBefore"
                label="Scan Days Before"
                rules={[
                  { required: true, message: 'Please enter number of days' },
                  { type: 'number', min: 1, max: 365, message: 'Must be between 1 and 365' },
                ]}
                extra="Number of days before current date to scan for KYC requests"
              >
                <Input
                  type="number"
                  min={1}
                  max={365}
                  disabled={!enabled}
                  addonAfter="days"
                />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="similarityThreshold"
                label="Similarity Threshold"
                rules={[
                  { required: true, message: 'Please enter similarity threshold' },
                  { type: 'number', min: 0, max: 1, message: 'Must be between 0 and 1' },
                ]}
                extra="Photo similarity scores below this threshold will be flagged as suspicious"
              >
                <Input
                  type="number"
                  min={0}
                  max={1}
                  step={0.1}
                  disabled={!enabled}
                  placeholder="0.7"
                />
              </Form.Item>

              <Form.Item
                name="photoComparisonService"
                label="Photo Comparison Service"
                rules={[{ required: true, message: 'Please select a comparison service' }]}
              >
                <Select disabled={!enabled}>
                  <Option value="aws">AWS Rekognition</Option>
                  <Option value="google">Google Cloud Vision</Option>
                </Select>
              </Form.Item>

              {form.getFieldValue('cronExpression') && (
                <div style={{ padding: 16, background: '#f5f5f5', borderRadius: 6 }}>
                  <h4>Schedule Preview</h4>
                  <p>{parseCronDescription(form.getFieldValue('cronExpression'))}</p>
                  <p>
                    <strong>Next execution:</strong> The batch will scan KYC requests from{' '}
                    {form.getFieldValue('scanDaysBefore')} days before execution date
                  </p>
                  <p>
                    <strong>Comparison service:</strong> {form.getFieldValue('photoComparisonService')?.toUpperCase()}
                  </p>
                  <p>
                    <strong>Threshold:</strong> {form.getFieldValue('similarityThreshold') * 100}% similarity minimum
                  </p>
                </div>
              )}
            </Col>
          </Row>

          <Divider />

          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              icon={<SaveOutlined />}
              loading={updateConfigMutation.isLoading}
              size="large"
            >
              Save Configuration
            </Button>
          </Form.Item>
        </Form>

        <Alert
          message="Important Notes"
          description={
            <ul style={{ paddingLeft: 20, marginBottom: 0 }}>
              <li>Scheduled tasks will only run when the scheduler is enabled</li>
              <li>Each execution creates a new batch processing task</li>
              <li>Historical comparisons are made against all previous KYC records for the same applicant</li>
              <li>Results can be viewed in the Batch Tasks page after execution</li>
              <li>Make sure your photo comparison service credentials are properly configured</li>
            </ul>
          }
          type="warning"
          style={{ marginTop: 16 }}
          showIcon
        />
      </Card>
    </div>
  );
};

export default SchedulerConfigPage;