#!/bin/bash
# Build and package script for TrojanBot++ Application

echo "Building TrojanBot++ Application..."

# Set environment variables
export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH

# Navigate to project directory
cd /vercel/sandbox/trojanbot-app

# Build with Maven
echo "Building with Maven..."
mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    echo "Build successful!"
    echo "JAR file created: target/trojanbot-app-0.0.1-SNAPSHOT.jar"
else
    echo "Build failed!"
    exit 1
fi

echo "Build completed successfully!"
echo ""
echo "To run the application:"
echo "  java -jar target/trojanbot-app-0.0.1-SNAPSHOT.jar"
echo ""
echo "Environment variables needed:"
echo "  REDIS_URL=redis://localhost:6379/0"
echo "  WEBHOOK_SECRET=your-secret-key"
echo "  GROK_URL=http://your-grok-api"
echo "  GROK_KEY=your-api-key"
echo "  GROK_SIGNING_SECRET=your-signing-secret"
