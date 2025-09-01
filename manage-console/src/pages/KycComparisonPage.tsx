import React from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Card, Descriptions, Button, Row, Col, Image, Table, Tag, Alert, Spin } from 'antd';
import { ArrowLeftOutlined, WarningOutlined } from '@ant-design/icons';
import { useQuery } from 'react-query';
import { auditService } from '../services/api';
import { KycAuditResult, SimilarityResult } from '../types';
import dayjs from 'dayjs';

const KycComparisonPage: React.FC = () => {
  const { auditId } = useParams<{ auditId: string }>();
  const navigate = useNavigate();

  const { data: auditResult, isLoading } = useQuery(
    ['auditResult', auditId],
    () => auditService.getAuditResult(auditId!),
    { enabled: !!auditId }
  );

  const getSimilarityColor = (score: number, threshold: number = 0.7) => {
    if (score < threshold) return 'red';
    if (score < threshold + 0.1) return 'orange';
    return 'green';
  };

  const getSimilarityStatus = (score: number, threshold: number = 0.7) => {
    return score < threshold ? 'Suspicious' : 'Normal';
  };

  const renderPhotoComparison = (currentPhotos: string[], historicalComparison: any, index: number) => {
    const columns = [
      {
        title: 'Current Photo Index',
        dataIndex: 'currentPhotoIndex',
        key: 'currentPhotoIndex',
      },
      {
        title: 'Historical Photo Index',
        dataIndex: 'historicalPhotoIndex',
        key: 'historicalPhotoIndex',
      },
      {
        title: 'Similarity Score',
        dataIndex: 'similarityScore',
        key: 'similarityScore',
        render: (score: number) => (
          <Tag color={getSimilarityColor(score)}>
            {(score * 100).toFixed(1)}%
          </Tag>
        ),
      },
      {
        title: 'Status',
        key: 'status',
        render: (record: SimilarityResult) => (
          <Tag color={getSimilarityColor(record.similarityScore)}>
            {getSimilarityStatus(record.similarityScore)}
          </Tag>
        ),
      },
    ];

    const hasSuspiciousResults = historicalComparison.similarities?.some(
      (s: SimilarityResult) => s.similarityScore < 0.7
    );

    return (
      <Card 
        key={index}
        title={`Historical Record ${index + 1} - ${historicalComparison.historicalDate}`}
        style={{ marginBottom: 16 }}
        extra={
          hasSuspiciousResults && (
            <Tag color="red" icon={<WarningOutlined />}>
              Contains Suspicious Results
            </Tag>
          )
        }
      >
        <Row gutter={16}>
          <Col span={12}>
            <Card size="small" title="Current Photos">
              <Row gutter={8}>
                {currentPhotos.map((photo, photoIndex) => (
                  <Col span={12} key={photoIndex}>
                    <div style={{ textAlign: 'center', marginBottom: 8 }}>
                      <div style={{ fontSize: '12px', color: '#666' }}>
                        Photo {photoIndex + 1}
                      </div>
                      <Image
                        width={100}
                        height={100}
                        src={photo}
                        alt={`Current photo ${photoIndex + 1}`}
                        style={{ objectFit: 'cover' }}
                        fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMIAAADDCAYAAADQvc6UAAABRWlDQ1BJQ0MgUHJvZmlsZQAAKJFjYGASSSwoyGFhYGDIzSspCnJ3UoiIjFJgf8LAwSDCIMogwMCcmFxc4BgQ4ANUwgCjUcG3awyMIPqyLsis7PPOq3QdDFcvjV3jOD1boQVTPQrgSkktTgbSf4A4LbmgqISBgTEFyFYuLykAsTuAbJEioKOA7DkgdjqEvQHEToKwj4DVhAQ5A9k3gGyB5IxEoBmML4BsnSQk8XQkNtReEOBxcfXxUQg1Mjc0dyHgXNJBSWpFCYh2zi+oLMpMzyhRcASGUqqCZ16yno6CkYGRAQMDKMwhqj/fAIcloxgHQqxAjIHBEugw5sUIsSQpBobtQPdLciLEVJYzMPBHMDBsayhILEqEO4DxG0txmrERhM29nYGBddr//5/DGRjYNRkY/l7////39v///y4Dmn+LgeHANwDrkl1AuO+pmgAAADhlWElmTU0AKgAAAAgAAYdpAAQAAAABAAAAGgAAAAAAAqACAAQAAAABAAAAwqADAAQAAAABAAAAwwAAAAD9b/HnAAAHlklEQVR4Ae3dP3Ik1RnG4W+FgYxY4Q9ItQ+gFBvAm..."
                      />
                    </div>
                  </Col>
                ))}
              </Row>
            </Card>
          </Col>
          
          <Col span={12}>
            <Card size="small" title="Historical Photos">
              <Row gutter={8}>
                {historicalComparison.historicalPhotos?.map((photo: string, photoIndex: number) => (
                  <Col span={12} key={photoIndex}>
                    <div style={{ textAlign: 'center', marginBottom: 8 }}>
                      <div style={{ fontSize: '12px', color: '#666' }}>
                        Photo {photoIndex + 1}
                      </div>
                      <Image
                        width={100}
                        height={100}
                        src={photo}
                        alt={`Historical photo ${photoIndex + 1}`}
                        style={{ objectFit: 'cover' }}
                        fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMIAAADDCAYAAADQvc6UAAABRWlDQ1BJQ0MgUHJvZmlsZQAAKJFjYGASSSwoyGFhYGDIzSspCnJ3UoiIjFJgf8LAwSDCIMogwMCcmFxc4BgQ4ANUwgCjUcG3awyMIPqyLsis7PPOq3QdDFcvjV3jOD1boQVTPQrgSkktTgbSf4A4LbmgqISBgTEFyFYuLykAsTuAbJEioKOA7DkgdjqEvQHEToKwj4DVhAQ5A9k3gGyB5IxEoBmML4BsnSQk8XQkNtReEOBxcfXxUQg1Mjc0dyHgXNJBSWpFCYh2zi+oLMpMzyhRcASGUqqCZ16yno6CkYGRAQMDKMwhqj/fAIcloxgHQqxAjIHBEugw5sUIsSQpBobtQPdLciLEVJYzMPBHMDBsayhILEqEO4DxG0txmrERhM29nYGBddr//5/DGRjYNRkY/l7////39v///y4Dmn+LgeHANwDrkl1AuO+pmgAAADhlWElmTU0AKgAAAAgAAYdpAAQAAAABAAAAGgAAAAAAAqACAAQAAAABAAAAwqADAAQAAAABAAAAwwAAAAD9b/HnAAAHlklEQVR4Ae3dP3Ik1RnG4W+FgYxY4Q9ItQ+gFBvAm..."
                      />
                    </div>
                  </Col>
                ))}
              </Row>
            </Card>
          </Col>
        </Row>
        
        <div style={{ marginTop: 16 }}>
            <Table
              size="small"
              columns={columns}
              dataSource={historicalComparison.similarities || []}
              pagination={false}
              rowKey={(record: SimilarityResult | undefined) =>
                record ? `${record.currentPhotoIndex}-${record.historicalPhotoIndex}` : ''
              }
              rowClassName={(record: SimilarityResult | undefined) =>
                record && record.similarityScore < 0.7 ? 'suspicious-row' : ''
              }
            />
        </div>
      </Card>
    );
  };

  if (isLoading) {
    return (
      <div style={{ textAlign: 'center', padding: '50px' }}>
        <Spin size="large" />
        <div style={{ marginTop: 16 }}>Loading comparison details...</div>
      </div>
    );
  }

  if (!auditResult) {
    return (
      <div style={{ textAlign: 'center', padding: '50px' }}>
        <Alert
          message="Audit Result Not Found"
          description="The requested audit result could not be found."
          type="error"
          showIcon
        />
      </div>
    );
  }

  const overallSuspicious = auditResult.status === 'SUSPICIOUS';
  const suspiciousComparisons = auditResult.historicalComparisons?.filter(comparison =>
    comparison.similarities?.some(s => s.similarityScore < 0.7)
  ).length || 0;

  return (
    <div>
      <style>{`
        .suspicious-row {
          background-color: #fff2f0 !important;
        }
        .suspicious-row:hover {
          background-color: #ffebe8 !important;
        }
      `}</style>
      
      <div style={{ marginBottom: 24 }}>
        <Button 
          icon={<ArrowLeftOutlined />} 
          onClick={() => navigate(-1)}
          style={{ marginBottom: 16 }}
        >
          Back
        </Button>
        
        {overallSuspicious && (
          <Alert
            message="Suspicious Activity Detected"
            description={`This KYC audit detected ${suspiciousComparisons} suspicious comparison(s) with historical records.`}
            type="error"
            icon={<WarningOutlined />}
            style={{ marginBottom: 16 }}
            showIcon
          />
        )}
      </div>

      <Card title="KYC Audit Details">
        <Descriptions bordered column={2}>
          <Descriptions.Item label="KYC ID">{auditResult.kycId}</Descriptions.Item>
          <Descriptions.Item label="Audit ID">{auditResult.auditId}</Descriptions.Item>
          <Descriptions.Item label="Applicant Name">{auditResult.applicantName}</Descriptions.Item>
          <Descriptions.Item label="Application Date">
            {dayjs(auditResult.applicationDate).format('YYYY-MM-DD')}
          </Descriptions.Item>
          <Descriptions.Item label="Audit Status">
            <Tag color={auditResult.status === 'SUSPICIOUS' ? 'red' : 'green'}>
              {auditResult.status}
            </Tag>
          </Descriptions.Item>
          <Descriptions.Item label="Historical Records">
            {auditResult.historicalComparisons?.length || 0}
          </Descriptions.Item>
          <Descriptions.Item label="Suspicious Comparisons" span={2}>
            <Tag color={suspiciousComparisons > 0 ? 'red' : 'green'}>
              {suspiciousComparisons} out of {auditResult.historicalComparisons?.reduce((acc, comp) => acc + (comp.similarities?.length || 0), 0) || 0} total comparisons
            </Tag>
          </Descriptions.Item>
        </Descriptions>
      </Card>

      <div style={{ marginTop: 24 }}>
        <Card title="Current KYC Photos">
          <Row gutter={16}>
            {auditResult.currentPhotos?.map((photo, index) => (
              <Col span={6} key={index}>
                <div style={{ textAlign: 'center' }}>
                  <div style={{ marginBottom: 8, fontWeight: 'bold' }}>
                    Photo {index + 1}
                  </div>
                  <Image
                    width={150}
                    height={150}
                    src={photo}
                    alt={`Current photo ${index + 1}`}
                    style={{ objectFit: 'cover' }}
                    fallback="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMIAAADDCAYAAADQvc6UAAABRWlDQ1BJQ0MgUHJvZmlsZQAAKJFjYGASSSwoyGFhYGDIzSspCnJ3UoiIjFJgf8LAwSDCIMogwMCcmFxc4BgQ4ANUwgCjUcG3awyMIPqyLsis7PPOq3QdDFcvjV3jOD1boQVTPQrgSkktTgbSf4A4LbmgqISBgTEFyFYuLykAsTuAbJEioKOA7DkgdjqEvQHEToKwj4DVhAQ5A9k3gGyB5IxEoBmML4BsnSQk8XQkNtReEOBxcfXxUQg1Mjc0dyHgXNJBSWpFCYh2zi+oLMpMzyhRcASGUqqCZ16yno6CkYGRAQMDKMwhqj/fAIcloxgHQqxAjIHBEugw5sUIsSQpBobtQPdLciLEVJYzMPBHMDBsayhILEqEO4DxG0txmrERhM29nYGBddr//5/DGRjYNRkY/l7////39v///y4Dmn+LgeHANwDrkl1AuO+pmgAAADhlWElmTU0AKgAAAAgAAYdpAAQAAAABAAAAGgAAAAAAAqACAAQAAAABAAAAwqADAAQAAAABAAAAwwAAAAD9b/HnAAAHlklEQVR4Ae3dP3Ik1RnG4W+FgYxY4Q9ItQ+gFBvAm..."
                  />
                </div>
              </Col>
            ))}
          </Row>
        </Card>
      </div>

      <div style={{ marginTop: 24 }}>
        <h3>Historical Comparisons</h3>
        {auditResult.historicalComparisons?.length ? (
          auditResult.historicalComparisons.map((comparison, index) =>
            renderPhotoComparison(auditResult.currentPhotos || [], comparison, index)
          )
        ) : (
          <Alert
            message="No Historical Records"
            description="No historical KYC records were found for this applicant."
            type="info"
            showIcon
          />
        )}
      </div>
    </div>
  );
};

export default KycComparisonPage;