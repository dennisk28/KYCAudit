# KYC Audit System

A comprehensive KYC (Know Your Customer) batch audit system that automatically detects anomalies in applicant photos by comparing them against historical records using AWS Rekognition or Google Cloud Vision API.

## System Architecture

- **Backend**: Java + Spring Boot
- **Frontend**: React + TypeScript + Ant Design
- **Database**: MongoDB (configurable to DynamoDB)
- **Photo Comparison**: AWS Rekognition / Google Cloud Vision API
- **Task Scheduling**: Quartz Scheduler

## Project Structure

```
kyc-audit-system/
├── kyc-audit-server/          # Backend Spring Boot application
├── manage-console/            # Frontend React application
├── batch-processor/           # Batch processing module
└── docker-compose.yml         # Docker container orchestration
```

## Features

### Core Functionality
- **Batch Processing**: Automated KYC audit processing for specified date ranges
- **Photo Comparison**: AI-powered facial similarity analysis using cloud services
- **Anomaly Detection**: Identifies suspicious differences in applicant photos over time
- **Task Scheduling**: Automated execution with configurable cron schedules

### Management Console
- **Batch Task Management**: Create, monitor, and manage batch processing tasks
- **Real-time Progress Tracking**: View processing status and completion statistics
- **Detailed Audit Results**: Examine individual KYC comparisons with photo displays
- **Scheduler Configuration**: Set up automated batch processing schedules
- **Filtering & Pagination**: Advanced search and filtering capabilities

### API Integration
- **External KYC System**: Mock API for testing and development
- **RESTful APIs**: Comprehensive REST endpoints for all system operations
- **Configurable Services**: Switch between AWS Rekognition and Google Cloud Vision

## Quick Start

### Prerequisites
- Docker and Docker Compose
- Java 17 (for local development)
- Node.js 18+ (for frontend development)
- MongoDB or AWS DynamoDB access
- AWS or Google Cloud credentials for photo comparison services

### Using Docker (Recommended)

1. **Clone and navigate to the project directory**
```bash
cd kyc-audit-system
```

2. **Build and start all services**
```bash
docker-compose up -d
```

3. **Access the applications**
- Management Console: http://localhost:3000
- Backend API: http://localhost:8080
- MongoDB: localhost:27017

### Local Development Setup

#### Backend Setup
```bash
cd kyc-audit-server
./mvnw clean install
./mvnw spring-boot:run
```

#### Frontend Setup
```bash
cd manage-console
npm install
npm start
```

## Configuration

### Database Configuration
The system supports both MongoDB and DynamoDB:

**MongoDB (Default)**:
```properties
spring.profiles.active=mongodb
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=kycaudit
```

**DynamoDB**:
```properties
spring.profiles.active=dynamodb
aws.dynamodb.enabled=true
aws.region=us-east-1
```

### Photo Comparison Services

**AWS Rekognition**:
```properties
aws.rekognition.enabled=true
aws.region=us-east-1
photo.comparison.service=aws
```

**Google Cloud Vision**:
```properties
google.cloud.vision.enabled=true
photo.comparison.service=google
```

### Batch Processing
```properties
batch.processing.max.concurrent.tasks=5
batch.processing.default.page.size=100
photo.comparison.similarity.threshold=0.7
```

## API Endpoints

### Batch Management
- `POST /api/batch/create` - Create new batch processing task
- `GET /api/batch/list` - List all batch tasks with filtering
- `GET /api/batch/{id}` - Get batch task details
- `POST /api/batch/{id}/start` - Start batch processing
- `GET /api/batch/{id}/results` - Get batch processing results

### Audit Results
- `GET /api/audit/{id}` - Get detailed audit comparison results

### Scheduler Configuration
- `POST /api/schedule/config` - Update scheduler configuration
- `GET /api/schedule/config` - Get current scheduler configuration

### Mock KYC System
- `GET /api/kyc/list` - Get KYC requests by date range
- `GET /api/kyc/{id}` - Get specific KYC request
- `GET /api/kyc/by-applicant` - Get historical KYC requests for applicant

## Usage Guide

### 1. Creating a Batch Processing Task

1. Navigate to the Batch Tasks page
2. Click "Create New Batch"
3. Configure:
   - Batch name
   - KYC scan date range
   - Similarity threshold (0-1, default 0.7)
   - Photo comparison service (AWS/Google)
4. Click "Save" to start processing

### 2. Monitoring Batch Progress

- View real-time progress bars and statistics
- Filter tasks by status, date range
- Access detailed results and suspicious findings

### 3. Reviewing Audit Results

1. Click "View Details" on any completed batch
2. Examine individual KYC audit results
3. Click "View Comparison" to see detailed photo comparisons
4. Review similarity scores and suspicious flags

### 4. Configuring Automated Scheduling

1. Go to "Scheduler Config" page
2. Enable scheduled processing
3. Set cron expression for execution timing
4. Configure scan range and comparison settings
5. Save configuration

### Example Cron Expressions
- `0 0 2 * * ?` - Daily at 2:00 AM
- `0 0 9 ? * MON` - Every Monday at 9:00 AM
- `0 */30 * * * ?` - Every 30 minutes

## Data Models

### Batch Task
```json
{
  "batchId": "string",
  "batchName": "string",
  "status": "PENDING|RUNNING|COMPLETED|FAILED",
  "scanDateRange": {
    "startDate": "date",
    "endDate": "date"
  },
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

### KYC Audit Result
```json
{
  "auditId": "string",
  "kycId": "string",
  "applicantName": "string",
  "status": "NORMAL|SUSPICIOUS",
  "currentPhotos": ["string"],
  "historicalComparisons": [{
    "historicalKycId": "string",
    "historicalDate": "date",
    "similarities": [{
      "currentPhotoIndex": "number",
      "historicalPhotoIndex": "number",
      "similarityScore": "number"
    }]
  }]
}
```

## Security Considerations

- API credentials should be stored as environment variables
- Database connections should use authentication
- Consider implementing API rate limiting for production use
- Photo URLs should be secured and time-limited
- Audit logs should be maintained for compliance

## Performance Optimization

- Batch processing uses configurable concurrency limits
- Database queries are optimized with proper indexing
- Frontend uses React Query for efficient data caching
- Images are loaded lazily with fallback support
- Pagination reduces memory usage for large datasets

## Troubleshooting

### Common Issues

**Backend won't start**:
- Check MongoDB connection
- Verify AWS/Google Cloud credentials
- Review application logs in `logs/` directory

**Frontend shows connection errors**:
- Ensure backend is running on port 8080
- Check CORS configuration
- Verify proxy settings in package.json

**Photo comparison fails**:
- Validate API credentials
- Check network connectivity
- Review service-specific error messages
- Ensure photo URLs are accessible

**Batch processing stalls**:
- Check external KYC API connectivity
- Review concurrency settings
- Monitor system resources
- Examine batch processing logs

## Development

### Adding New Photo Comparison Services

1. Implement `PhotoComparisonService` interface
2. Add service configuration properties
3. Register as Spring component with conditions
4. Update factory service detection logic
5. Add frontend service option

### Extending Data Models

1. Update entity classes in `model/` package
2. Modify repository interfaces if needed
3. Update DTOs and API contracts
4. Adjust frontend TypeScript interfaces
5. Run database migrations if necessary

## Contributing

1. Follow existing code style and patterns
2. Add unit tests for new functionality  
3. Update documentation for API changes
4. Test with both MongoDB and DynamoDB
5. Verify frontend responsiveness

## License

This project is intended for educational and demonstration purposes.