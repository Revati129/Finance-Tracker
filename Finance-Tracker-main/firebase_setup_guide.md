# 🔥 Firebase Setup Guide

Complete step-by-step guide to set up Firebase Firestore for the Smart Finance Tracker.

---

## Step 1: Create a Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **"Add project"**
3. Enter project name: `smart-finance-tracker` (or any name)
4. Enable/disable Google Analytics (optional)
5. Click **"Create project"**
6. Wait for project creation to complete

---

## Step 2: Enable Firestore Database

1. In the Firebase Console, click **"Build"** → **"Firestore Database"**
2. Click **"Create database"**
3. Choose **"Start in test mode"** (for development)
   - ⚠️ For production: set proper security rules
4. Select a Firestore location closest to your users
5. Click **"Enable"**

---

## Step 3: Generate Service Account Key

1. In Firebase Console, click the **⚙️ gear icon** → **"Project settings"**
2. Go to the **"Service accounts"** tab
3. Click **"Generate new private key"**
4. Click **"Generate key"** to download the JSON file
5. **Rename** the downloaded file to `firebase-service-account.json`
6. **Move** it to: `backend/src/main/resources/firebase-service-account.json`

> ⚠️ **IMPORTANT**: Never commit this file to version control! Add it to `.gitignore`.

---

## Step 4: Firestore Collections

The application automatically creates collections when data is first inserted. The structure is:

### `users` Collection
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "$2a$12$...",  // BCrypt hash
  "role": "USER",
  "refreshToken": "eyJhbGciOiJIUzI...",
  "createdAt": "2024-01-15T10:30:00"
}
```

### `expenses` Collection
```json
{
  "userId": "auto_generated_doc_id",
  "title": "Grocery Shopping",
  "amount": 85.50,
  "category": "Food",
  "date": "2024-01-15",
  "notes": "Weekly groceries from Walmart",
  "recurring": false,
  "createdAt": "2024-01-15T10:45:00"
}
```

### `budgets` Collection
```json
{
  "userId": "auto_generated_doc_id",
  "month": 1,
  "year": 2024,
  "budgetAmount": 3000.00,
  "categoryLimits": {
    "Food": 800.00,
    "Entertainment": 200.00,
    "Transport": 300.00
  },
  "createdAt": "2024-01-01T00:00:00"
}
```

---

## Step 5: Firestore Security Rules (Production)

For production, replace the default rules with:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can only access their own data
    match /users/{userId} {
      allow read, write: if request.auth != null;
    }
    
    match /expenses/{expenseId} {
      allow read, write: if request.auth != null 
        && resource.data.userId == request.auth.uid;
    }
    
    match /budgets/{budgetId} {
      allow read, write: if request.auth != null 
        && resource.data.userId == request.auth.uid;
    }
  }
}
```

> Note: Since we're using the Admin SDK in Spring Boot (server-side), these rules apply only if you access Firestore directly from client-side code.

---

## Step 6: Firestore Indexes

The application uses several compound queries. If you encounter index errors, create the following composite indexes in the Firebase Console under **Firestore Database → Indexes**:

### Required Indexes

| Collection | Fields                                          | Order      |
|------------|------------------------------------------------|------------|
| expenses   | userId (Ascending), date (Descending)           | Composite  |
| expenses   | userId (Ascending), category (Ascending), date (Descending) | Composite |
| budgets    | userId (Ascending), month (Ascending), year (Ascending) | Composite |
| budgets    | userId (Ascending), year (Descending), month (Descending) | Composite |

> Firestore will automatically suggest creating required indexes in the error messages. Follow the provided links to create them with one click.

---

## Troubleshooting

### Common Issues

1. **"Failed to initialize Firebase"**
   - Ensure `firebase-service-account.json` is in `src/main/resources/`
   - Check that the JSON file is valid and not truncated

2. **"Permission denied" errors**
   - Check Firestore security rules
   - Ensure the service account has proper permissions

3. **"Index not found" errors**
   - Create the required composite indexes (see Step 6)
   - Firestore error messages include a direct link to create the index

4. **"Could not find or load main class"**
   - Run `mvn clean install` to rebuild the project
   - Ensure Java 17 is installed and configured

---

## Environment Variables (Optional)

Instead of placing the service account JSON in the resources folder, you can use environment variables:

```properties
# application.properties
firebase.config.path=file:/path/to/firebase-service-account.json
```

Or set via environment:
```bash
export FIREBASE_CONFIG_PATH=/path/to/firebase-service-account.json
```
