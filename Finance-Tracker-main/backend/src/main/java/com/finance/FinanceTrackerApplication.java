package com.finance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Smart Personal Finance Tracker - Main Application
 * 
 * A comprehensive full-stack finance management application featuring:
 * - JWT-based authentication with role-based access control
 * - Expense tracking with categorization and filtering
 * - Budget management with overspending alerts
 * - AI-powered spending insights and suggestions
 * - CSV/PDF report generation
 * - Real-time analytics dashboard
 * 
 * Built with Spring Boot 3.x + Firebase Firestore
 */
@SpringBootApplication
@EnableScheduling
public class FinanceTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceTrackerApplication.class, args);
    }
}
