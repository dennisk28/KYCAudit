# Build script for the entire KYC Audit System

echo "Building KYC Audit System..."

echo "1. Building backend..."
cd kyc-audit-server
./mvnw clean package -DskipTests
cd ..

echo "2. Building frontend..."
cd manage-console
npm install
npm run build
cd ..

echo "3. Building Docker containers..."
docker-compose build

echo "Build completed successfully!"
echo ""
echo "To start the system:"
echo "docker-compose up -d"
echo ""
echo "Access points:"
echo "- Management Console: http://localhost:3000"
echo "- Backend API: http://localhost:8080"
echo "- API Documentation: http://localhost:8080/swagger-ui.html"