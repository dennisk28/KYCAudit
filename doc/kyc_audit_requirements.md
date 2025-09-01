# KYC批量审计系统需求文档

## 项目概述
开发一个KYC批量审计系统，通过照片比对技术自动检测申请人的历史KYC请求中是否存在异常差异，提供管理界面进行任务调度和结果查看。

## 系统架构
- **后端**: Java + Spring Framework
- **前端**: React + TypeScript
- **数据库**: MongoDB / AWS DynamoDB (可配置切换)
- **第三方服务**: AWS Rekognition / Google Cloud Vision API (可配置切换)

## 模块结构
```
kyc-audit-system/
├── kyc-audit-server/          # 后端服务模块
├── manage-console/            # 前端管理控制台模块
└── batch-processor/           # 批处理程序模块
```

## 核心功能需求

### 1. 批处理审计引擎
**功能描述**: 对指定日期范围内的KYC请求进行批量照片比对审计

**输入参数**:
- 审计日期范围 (开始日期 - 结束日期)
- 相似度阈值 (低于此值认为存在异常)

**处理流程**:
1. 读取指定日期范围内的所有KYC请求
2. 对每个KYC请求:
   - 提取申请人基本信息 (姓名、出生日期、照片)
   - 查找同一申请人的历史KYC请求 (日期小于当前请求)
   - 使用第三方API比对当前照片与历史照片
   - 记录相似度结果
3. 生成异常报告列表

**异常判定标准**:
- 当前照片与任一历史照片的相似度低于设定阈值

### 2. 第三方照片比对API集成
**支持的服务商**:
- AWS Rekognition
- Google Cloud Vision API
- 预留接口支持自研模型

**API功能**:
- 输入: 一张目标照片 + 多张比对照片
- 输出: 每张比对照片与目标照片的相似度分数

**配置要求**:
- 支持运行时切换不同的服务商
- 配置文件管理API密钥和端点

### 3. 任务调度系统
**调度方式**:
- 定时调度: 支持cron表达式配置执行时间和频次
- 手动触发: 通过管理控制台立即启动批处理

**任务管理**:
- 任务状态跟踪 (等待中、执行中、已完成、失败)
- 任务日志记录
- 并发控制

### 4. 管理控制台 (manage-console)

#### 4.1 批处理任务列表页面
**显示字段**:
- 批处理名称
- 开始时间
- 结束时间  
- 扫描KYC起止日期
- 当前状态
- 检查的KYC总数
- 可能有问题的数量
- 操作按钮 (查看详情、重新执行)

**功能**:
- 分页显示
- 按日期范围筛选
- 按状态筛选
- 手动启动新的批处理任务

#### 4.2 批处理详情页面
**基本信息**:
- 批处理任务配置参数
- 执行统计数据
- 进度条显示

**KYC请求列表**:
- KYC基本信息 (申请人姓名、申请日期等)
- 找到的历史请求数量
- 差异小于阈值的数量
- 差异大于阈值的数量
- 检查状态 (正常/异常)

**筛选功能**:
- 按申请日期筛选
- 按检查状态筛选 (正常/异常)

#### 4.3 KYC比对详情页面
**当前KYC信息**:
- 申请人基本信息
- 申请日期
- 当前照片展示

**历史KYC对比**:
- 历史请求列表 (按日期排序)
- 每个历史请求的照片
- 相似度分数显示
- 异常标识 (红色高亮低于阈值的结果)

#### 4.4 任务配置页面
**调度配置**:
- Cron表达式设置
- 审计日期范围配置
- 相似度阈值设置
- 启用/禁用定时任务

**手动执行**:
- 临时任务参数设置
- 立即执行按钮

## 数据模型设计

### KYC请求数据 (外部系统)
```json
{
  "kycId": "string",
  "applicantName": "string", 
  "birthDate": "date",
  "applicationDate": "date",
  "photos": ["string"], // 照片URL数组
  "status": "string"
}
```

### 批处理任务记录
```json
{
  "batchId": "string",
  "batchName": "string",
  "startTime": "datetime",
  "endTime": "datetime", 
  "scanDateRange": {
    "startDate": "date",
    "endDate": "date"
  },
  "status": "string", // PENDING, RUNNING, COMPLETED, FAILED
  "configuration": {
    "similarityThreshold": "number",
    "photoComparisonService": "string"
  },
  "statistics": {
    "totalKycChecked": "number",
    "suspiciousCount": "number",
    "processedCount": "number"
  }
}
```

### KYC审计结果
```json
{
  "auditId": "string",
  "batchId": "string",
  "kycId": "string",
  "applicantName": "string",
  "applicationDate": "date",
  "currentPhotos": ["string"],
  "historicalComparisons": [
    {
      "historicalKycId": "string",
      "historicalDate": "date", 
      "historicalPhotos": ["string"],
      "similarities": [
        {
          "currentPhotoIndex": "number",
          "historicalPhotoIndex": "number", 
          "similarityScore": "number"
        }
      ]
    }
  ],
  "status": "string", // NORMAL, SUSPICIOUS
  "createdAt": "datetime"
}
```

## API设计

### 后端API端点 (kyc-audit-server)
```
POST /api/batch/create           # 创建批处理任务
GET  /api/batch/list             # 获取批处理任务列表
GET  /api/batch/{id}             # 获取批处理任务详情
POST /api/batch/{id}/start       # 手动启动批处理任务
GET  /api/batch/{id}/results     # 获取批处理结果列表
GET  /api/audit/{id}             # 获取KYC审计详情
POST /api/schedule/config        # 配置定时任务
GET  /api/schedule/config        # 获取定时任务配置
```

### 外部KYC系统API (Mock)
```
GET  /api/kyc/list               # 获取KYC请求列表
GET  /api/kyc/{id}               # 获取KYC请求详情
GET  /api/kyc/by-applicant       # 根据申请人查询历史KYC请求
```

### 第三方照片比对API
```
POST /compare-faces              # 照片相似度比对
```

## 技术要求

### 后端技术栈
- **框架**: Spring Boot
- **数据库**: MongoDB / AWS DynamoDB (配置化切换)
- **任务调度**: Spring Scheduler / Quartz
- **HTTP客户端**: RestTemplate / WebClient
- **配置管理**: Spring Profiles

### 前端技术栈
- **框架**: React 18 + TypeScript
- **状态管理**: React Query + Context API
- **UI组件**: Ant Design / Material-UI
- **路由**: React Router v6
- **HTTP客户端**: Axios

### 部署和运维
- **容器化**: Docker
- **日志**: SLF4J + Logback
- **监控**: 集成健康检查端点
- **错误处理**: 全局异常处理机制

## 开发阶段

### Phase 1: 基础架构搭建
- 创建三个模块的项目结构
- 配置数据库连接 (支持MongoDB/DynamoDB切换)
- 实现Mock KYC API
- 搭建基础的Spring Boot后端服务

### Phase 2: 核心功能开发
- 实现照片比对API集成
- 开发批处理执行引擎
- 实现任务调度功能
- 完成数据模型和存储层

### Phase 3: 管理控制台开发
- 构建React前端项目
- 实现批处理任务管理界面
- 开发KYC审计结果查看页面
- 实现任务配置和调度设置

### Phase 4: 集成测试和优化
- 端到端功能测试
- 性能优化
- 错误处理完善
- 用户体验优化

## 非功能性需求
- **性能**: 支持大批量KYC数据处理
- **可扩展性**: 模块化设计，易于扩展新的比对算法
- **可靠性**: 异常情况下的任务恢复机制
- **安全性**: API访问控制和数据加密
- **可维护性**: 清晰的日志记录和错误追踪