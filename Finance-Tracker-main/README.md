# 🔥 Smart Personal Finance Tracker

A comprehensive, full-stack personal finance management application built with modern technologies.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)
![React](https://img.shields.io/badge/React-18-blue)
![Firebase](https://img.shields.io/badge/Firebase-Firestore-yellow)

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Prerequisites](#-prerequisites)
- [Setup Instructions](#-setup-instructions)
- [API Documentation](#-api-documentation)
- [Deployment](#-deployment)

---

## ✨ Features

### 🔐 Authentication & Security
- User registration and login with JWT tokens
- BCrypt password hashing
- Refresh token system for seamless session management
- Role-based access control (USER, ADMIN)
- Stateless authentication

### 💰 Expense Management
- Add, update, and delete expenses
- Categorization (Food, Transport, Entertainment, etc.)
- Multi-filter support: category, date range, amount range
- Pagination for large datasets
- Recurring expense tracking

### 📊 Budget Management
- Set monthly budgets
- Category-specific spending limits
- Real-time budget vs spending tracking
- Budget exceeded alerts

### 🧠 AI Insights
- Overspending detection
- Monthly spending comparison
- Category-level trend analysis
- Actionable suggestions
- Financial health score (0-100)

### 📄 Reports
- Export expenses as CSV
- Export expenses as PDF with formatted tables

### 🎨 Premium UI
- Glassmorphism design with smooth gradients
- Dark mode toggle
- Responsive design (mobile-friendly)
- Chart.js visualizations (line, bar, doughnut)
- Micro-animations and hover effects

---

## 🔧 Tech Stack

| Layer     | Technology                                    |
|-----------|-----------------------------------------------|
| Backend   | Java 17, Spring Boot 3.2, Spring Security     |
| Auth      | JWT (JJWT), BCrypt                             |
| Database  | Firebase Firestore (NoSQL)                     |
| Frontend  | React 18, Vite, React Router 6                |
| Charts    | Chart.js 4, react-chartjs-2                   |
| HTTP      | Axios                                          |
| PDF       | iText 7                                        |
| CSV       | OpenCSV                                        |
| API Docs  | Swagger / OpenAPI (springdoc)                  |
| Container | Docker (multi-stage build)                     |

---

## 🏗️ Architecture

```
┌──────────────┐     ┌──────────────────────────────────────────┐
│   React      │     │           Spring Boot Backend            │
│   Frontend   │────▶│  Controller → Service → Repository      │
│   (Vite)     │     │                    │                     │
└──────────────┘     │           Firebase Firestore             │
                     └──────────────────────────────────────────┘
```

- **MVC Pattern**: Controller → Service → Repository
- **DTO Pattern**: Clean API contracts
- **Global Exception Handling**: Structured error responses
- **JWT Filter Chain**: Stateless request authentication

---

## 📋 Prerequisites

- **Java 17** (JDK)
- **Maven 3.8+**
- **Node.js 18+** and npm
- **Firebase project** with Firestore enabled
- **Git** (optional)

---

## 🚀 Setup Instructions

### Step 1: Firebase Setup

Follow the [Firebase Setup Guide](firebase_setup_guide.md) to:
1. Create a Firebase project
2. Enable Firestore
3. Download your service account JSON key
4. Place it at `backend/src/main/resources/firebase-service-account.json`

### Step 2: Backend Setup

```bash
# Navigate to backend directory
cd backend

# Set JWT_SECRET to a strong random value (at least 32 bytes); do not commit it.
# PowerShell: $env:JWT_SECRET = '<strong-random-value>'
# Bash: export JWT_SECRET='<strong-random-value>'

# Build the project
mvn clean install -DskipTests

# Run the application
mvn spring-boot:run
```

The backend will start at **http://localhost:8080**

### Step 3: Frontend Setup

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

The frontend will start at **http://localhost:5173**

### Step 4: Access the Application

1. Open **http://localhost:5173** in your browser
2. Register a new account
3. Start tracking your finances!

---

## 📡 API Documentation

### Swagger UI
After starting the backend, visit:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

### API Endpoints

#### Authentication
| Method | Endpoint            | Description          |
|--------|---------------------|----------------------|
| POST   | /api/auth/register  | Register new user    |
| POST   | /api/auth/login     | User login           |
| POST   | /api/auth/refresh   | Refresh access token |

#### Expenses
| Method | Endpoint          | Description                    |
|--------|-------------------|--------------------------------|
| GET    | /api/expenses     | List expenses (with filters)   |
| GET    | /api/expenses/:id | Get single expense             |
| POST   | /api/expenses     | Create new expense             |
| PUT    | /api/expenses/:id | Update expense                 |
| DELETE | /api/expenses/:id | Delete expense                 |

#### Budgets
| Method | Endpoint              | Description               |
|--------|-----------------------|---------------------------|
| GET    | /api/budgets          | List all budgets          |
| GET    | /api/budgets/status   | Get budget vs spending    |
| POST   | /api/budgets          | Set monthly budget        |
| DELETE | /api/budgets/:id      | Delete budget             |

#### Analytics
| Method | Endpoint                     | Description              |
|--------|------------------------------|--------------------------|
| GET    | /api/analytics/dashboard     | Dashboard overview data  |
| GET    | /api/analytics/monthly-trend | 6-month spending trend   |
| GET    | /api/analytics/categories    | Category breakdown       |
| GET    | /api/analytics/insights      | AI spending insights     |
| GET    | /api/analytics/daily         | Daily spending data      |
| GET    | /api/analytics/recent        | Recent transactions      |

#### Reports
| Method | Endpoint          | Description          |
|--------|-------------------|----------------------|
| GET    | /api/reports/csv   | Download CSV report  |
| GET    | /api/reports/pdf   | Download PDF report  |

---

## 🐳 Docker

### Build and Run

```bash
# Backend
cd backend
docker build -t finance-tracker-backend .
docker run -p 8080:8080 finance-tracker-backend

# Frontend (after building)
cd frontend
npm run build
# Serve with any static file server
```

---

## 🚀 Deployment

### Backend (Render / Railway)
1. Push code to GitHub
2. Connect repo to Render/Railway
3. Set build command: `mvn clean package -DskipTests`
4. Set start command: `java -jar target/*.jar`
5. Add environment variables for JWT secret and Firebase config

### Frontend (Vercel / Netlify)
1. Set build command: `npm run build`
2. Set output directory: `dist`
3. Set `VITE_API_URL` environment variable to your backend URL

---

## 📁 Project Structure

```
smart-finance-tracker/
├── backend/
│   ├── src/main/java/com/finance/
│   │   ├── controller/        # REST API controllers
│   │   ├── service/           # Business logic
│   │   ├── repository/        # Firebase Firestore DAOs
│   │   ├── model/             # Data models (POJOs)
│   │   ├── dto/               # Data Transfer Objects
│   │   ├── security/          # JWT & auth components
│   │   ├── config/            # App configuration
│   │   ├── exception/         # Error handling
│   │   └── FinanceTrackerApplication.java
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── firebase-service-account.json
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── components/        # Reusable UI components
│   │   ├── pages/             # Page-level components
│   │   ├── services/          # API integration
│   │   ├── App.js
│   │   ├── index.js
│   │   └── styles.css
│   ├── package.json
│   └── .env
├── postman_collection.json
├── README.md
└── firebase_setup_guide.md
```

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
