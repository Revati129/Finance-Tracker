#!/bin/bash
# ============================================
# Smart Finance Tracker - Backend Start Script
# ============================================
# This script builds and runs the Spring Boot backend.
# Prerequisites: Java 17+ (JAVA_HOME or java in PATH)
# ============================================

echo ""
echo "===================================================="
echo "  Smart Personal Finance Tracker - Backend"
echo "===================================================="
echo ""

# Check Java
if ! command -v java &> /dev/null; then
    echo "[ERROR] Java is not installed or not in PATH!"
    echo "Please install Java 17+ and try again."
    exit 1
fi

echo "[INFO] Java version:"
java -version 2>&1 | head -1
echo ""

# Check firebase config
if [ ! -f "src/main/resources/firebase-service-account.json" ]; then
    echo "[WARNING] firebase-service-account.json not found!"
    echo "[WARNING] Please place your Firebase service account key in:"
    echo "          src/main/resources/firebase-service-account.json"
    echo ""
fi

# Make mvnw executable
chmod +x mvnw

echo "[INFO] Building project..."
./mvnw clean package -DskipTests -q
if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] Build failed! Check the errors above."
    exit 1
fi

echo ""
echo "[INFO] Build successful!"
echo "[INFO] Starting Smart Finance Tracker Backend..."
echo "[INFO] Server will start at http://localhost:8080"
echo "[INFO] Swagger UI: http://localhost:8080/swagger-ui.html"
echo "[INFO] Press Ctrl+C to stop."
echo ""

./mvnw spring-boot:run
