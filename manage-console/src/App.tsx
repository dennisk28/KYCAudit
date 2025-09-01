import React from 'react';
import { Routes, Route } from 'react-router-dom';
import { Layout, Menu, ConfigProvider } from 'antd';
import { DashboardOutlined, ScheduleOutlined, SettingOutlined } from '@ant-design/icons';
import { Link, useLocation } from 'react-router-dom';
import BatchListPage from './pages/BatchListPage';
import BatchDetailsPage from './pages/BatchDetailsPage';
import KycComparisonPage from './pages/KycComparisonPage';
import SchedulerConfigPage from './pages/SchedulerConfigPage';

const { Header, Content, Sider } = Layout;

const App: React.FC = () => {
  const location = useLocation();

  return (
    <ConfigProvider>
      <Layout style={{ minHeight: '100vh' }}>
        <Header style={{ display: 'flex', alignItems: 'center', background: '#001529' }}>
          <div style={{ color: 'white', fontSize: '20px', fontWeight: 'bold' }}>
            KYC Audit Management Console
          </div>
        </Header>
        <Layout>
          <Sider width={200} style={{ background: '#fff' }}>
            <Menu
              mode="inline"
              selectedKeys={[location.pathname]}
              style={{ height: '100%', borderRight: 0 }}
            >
              <Menu.Item key="/" icon={<DashboardOutlined />}>
                <Link to="/">Batch Tasks</Link>
              </Menu.Item>
              <Menu.Item key="/scheduler" icon={<ScheduleOutlined />}>
                <Link to="/scheduler">Scheduler Config</Link>
              </Menu.Item>
            </Menu>
          </Sider>
          <Layout style={{ padding: '24px' }}>
            <Content
              style={{
                background: '#fff',
                padding: 24,
                margin: 0,
                minHeight: 280,
              }}
            >
              <Routes>
                <Route path="/" element={<BatchListPage />} />
                <Route path="/batch/:batchId" element={<BatchDetailsPage />} />
                <Route path="/audit/:auditId" element={<KycComparisonPage />} />
                <Route path="/scheduler" element={<SchedulerConfigPage />} />
              </Routes>
            </Content>
          </Layout>
        </Layout>
      </Layout>
    </ConfigProvider>
  );
};

export default App;