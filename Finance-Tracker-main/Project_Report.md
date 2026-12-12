<div align="center">

# PROJECT REPORT
# SMART PERSONAL FINANCE TRACKER

### Submitted in partial fulfillment of the requirements 
### for the award of the Degree of
### Bachelor of Technology / Science
### in
### Computer Science & Engineering

<br/><br/>

**Submitted By:**
[Student Name 1] - [Roll Number 1]
[Student Name 2] - [Roll Number 2]
[Student Name 3] - [Roll Number 3]

<br/><br/>

**Under the Guidance of:**
[Guide Name]
[Designation]

<br/><br/>

**[College Name]**
**[Department Name]**
**[Academic Year]**

</div>

<div style="page-break-after: always"></div>

# CERTIFICATE

This is to certify that the project report entitled **"Smart Personal Finance Tracker"** submitted by **[Student Names / Roll Numbers]** in partial fulfillment of the requirements for the award of the Degree of ____________ in Computer Science and Engineering is a record of original work carried out by them under my supervision and guidance. The project has not been submitted to any other University or Institution for the award of any degree or diploma.

<br/><br/>

**Date:** ____________
**Place:** ____________

<br/><br/><br/>

_______________________ &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; _______________________
**(Signature of Guide)** &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; **(Signature of HOD)**
**Name of Guide:** &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; **Name of HOD:**
**Designation:** &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; **Designation:**

<div style="page-break-after: always"></div>

# ACKNOWLEDGEMENT

We would like to express our profound gratitude and deep regards to our guide, **[Guide Name]**, for their exemplary guidance, monitoring, and constant encouragement throughout the course of this project. The blessing, help, and guidance given by them from time to time shall carry us a long way in our journey of life on which we form the framework of this project.

We also take this opportunity to express a deep sense of gratitude to our respected Head of Department, **[HOD Name]**, and our Principal, **[Principal Name]**, for providing us with the necessary infrastructure and a conducive environment to carry out this project work successfully. 

Finally, we would like to thank our parents and friends for their constant support, motivation, and valuable suggestions during the execution of this project.

**Project Members:**
1. [Student Name 1]
2. [Student Name 2]
3. [Student Name 3]

<div style="page-break-after: always"></div>

# ABSTRACT

Managing personal finances is one of the most critical challenges individuals face in the modern era. The traditional methods of tracking expenses, such as maintaining physical diaries or complex Excel spreadsheets, are tedious, prone to human error, and lack real-time insights. To solve this problem, the **"Smart Personal Finance Tracker"** has been developed as a comprehensive, modern, and intelligent full-stack web application designed to help individuals monitor their income, track daily expenditures, and maintain monthly budgets efficiently.

The application leverages a robust microservice-oriented architecture using **Java Spring Boot** for the backend engine and **React.js** for building a dynamic, responsive user interface. Security is prioritized by implementing **Spring Security with JSON Web Tokens (JWT)**, ensuring individual user data remains private and securely authenticated. The data layer utilizes **Firebase Firestore**, a NoSQL cloud database, enabling high-speed data retrieval and flexible document-based storage.

Key functionalities include secure user registration and login, real-time dashboard analytics populated via **Chart.js**, categorized expense logging, and specific monthly budget threshold management. Additionally, the system provides export capabilities, allowing users to download their financial records in CSV and PDF formats for local archiving and offline financial planning. Ultimately, this platform provides an intuitive, robust, and automated solution that empowers users to gain complete transparency over their financial health and work proactively toward their economic goals.

<div style="page-break-after: always"></div>

# CHAPTER 1: INTRODUCTION

## 1.1 Overview & Motivation
Financial literacy and active tracking of cash flow are essential pillars of a secure livelihood. Many people struggle with maintaining a healthy balance between their income and their diverse daily expenses. Without active tracking, it is remarkably easy to overspend in specific categories like entertainment or dining out. While the market contains various personal finance applications, many are cluttered with unnecessary premium features, intrusive advertisements, or compromise the user's data privacy.

The motivation behind building the "Smart Personal Finance Tracker" is to provide an accessible, streamlined, and secure platform focused entirely on the user's core financial tracking needs. The goal is to strip away unnecessary complexity and provide a clean, visually appealing dashboard that shows exactly where the user's money is going. By building the platform from scratch using modern web technologies like React.js and Spring Boot, we ensure full control over user data securely stored in Firebase, offering a reliable alternative to commercial budgeting software.

## 1.2 Problem Definition
Currently, individuals attempting to manually manage their finances face several difficulties:
1. **Lack of Instant Visualization:** Spreadsheets require manual formulation and do not dynamically graph current spending against a predefined budget without extensive technical setup.
2. **Data Accessibility:** Localized records (like Excel files on a single computer) restrict a user from instantly updating their expenses from anywhere.
3. **Absence of Immediate Alerts:** Users lack a system that automatically notifies them when their spending in a category approaches or surpasses their allocated budget.
4. **Poor Security:** Pen-and-paper tracking or unlocked spreadsheets offer virtually no protection of sensitive financial data against unauthorized access.

The "Smart Personal Finance Tracker" directly addresses these problems by providing a cloud-based, visually interactive, and mathematically accurate platform accessible on any web browser, completely heavily authenticated to protect user privacy.

## 1.3 Scope & Limitations
**Scope:**
* **Authentication:** A secure, token-based (JWT) login and registration system. 
* **Expense Tracking:** Ability to add, modify, view, and delete daily expenses under standard categories (e.g., Food, Transport, Utilities).
* **Budgeting System:** Setting up monthly spending limits and receiving visual indications of budget consumption.
* **Analytics Dashboard:** Graphical breakdowns of past and current spending patterns.
* **Report Generation:** Export functionalities to acquire records in standard formats like CSV file.

**Limitations:**
* **Bank Integration:** The current application does not dynamically sync with live banking APIs (like Plaid) and requires manual input of expenses.
* **Currency Support:** The initial scope is standardized around a single currency value, lacking real-time exchange rate conversions.
* **Network Dependency:** Given its cloud-based NoSQL backend, an active internet connection is strictly required for modifying or fetching data.

<div style="page-break-after: always"></div>

# CHAPTER 2: SYSTEM ARCHITECTURE & METHODOLOGY

## 2.1 Architecture Overview
The system employs a standard **Client-Server Architecture**, decoupled via REST API endpoints. It follows the MVC (Model-View-Controller) design pattern on the backend, cleanly separating database entities, data processing logic, and request-handling layers.

1. **Frontend (Client Tier):** Built using React.js. It handles the Document Object Model (DOM) rendering, state management (via React Hooks), user interactions, and visual charting. All network requests are handled dynamically through the Axios library.
2. **Backend (Application Tier):** Developed in Java utilizing the Spring Boot framework. It comprises REST controllers, business services, configuration classes (CORS, Security), and repository interfaces. It enforces business rules and processes incoming JSON payloads.
3. **Database (Data Tier):** Firebase Firestore serves as the persistent cloud storage. Firestore utilizes a NoSQL structure organizing data into Collections (e.g., users, expenses, budgets) rather than rigid relational tables, which provides incredible flexibility when adapting models.

## 2.2 System Flow Explanation
When a user accesses the smart application, the flow is as follows:
1. **Accessing the UI:** The React application is loaded in the browser. Unauthenticated users are strictly routed to the Login/Registration screen.
2. **Action Dispatch:** When the user performs an action (e.g., submitting an expense form), React captures the state, converts it into a JSON object, and initiates an Axios `POST` request.
3. **API Routing:** The Spring Boot backend listens on port 8080. The `DispatcherServlet` routes the HTTP request to the corresponding `ExpenseController`.
4. **Security Check:** Before reaching the controller, the `JwtFilter` intercepts the request, grabs the Authorization header, and mathematically verifies the JWT token.
5. **Business Logic:** Upon security clearance, the controller passes the validated Data Transfer Object (DTO) to the `ExpenseService`. The service applies logic, such as attaching the correctly parsed `userId` to the expense payload.
6. **Data Persistence:** The `ExpenseRepository` creates an `ApiFuture` to asynchronously push the transformed Map data to the Firebase Firestore `expenses` collection.
7. **Response cycle:** Firestore confirms the document creation, Spring Boot builds an HTTP 201 Created Response alongside the new entity object, and Axios returns this data to React, which intelligently re-renders the dashboard screen instantly.

## 2.3 JWT Authentication Flow
The security model operates on a purely **Stateless** basis.
* **Login Phase:** The user sends their raw username and password. The Spring `AuthService` queries Firebase for the user document. The registered hash is checked against the raw password using `BCryptPasswordEncoder`. If matched, `JwtUtil` issues a digitally signed, time-limited token containing the user's subject identifier (sub).
* **Token Storage:** The frontend receives the JWT and securely tucks it away in local storage.
* **Authorization Phase:** On every subsequent API hit, an Axios request interceptor injects the token into the headers as `Bearer <token>`. The backend validates the signature, ensuring the user is legitimate without relying on vulnerable server-side sessions.

<div style="page-break-after: always"></div>

# CHAPTER 3: SOFTWARE REQUIREMENT SPECIFICATION (SRS)

## 3.1 Functional Requirements
Functional requirements define the core behavior and systems the application must execute.
1. **User Identity Management:**
   * The system shall allow users to register an account using a unique email and username.
   * The system must securely hash passwords using the BCrypt algorithm prior to storage.
   * The system must issue a valid session JWT upon correct credential submission.
2. **Expense Operations:**
   * Users shall be able to input expenses specifying an amount, category, date, and description.
   * Users shall be able to fetch all their previously logged expenses sorted efficiently.
   * Users shall have the ability to delete accidental records.
3. **Budget and Analytics:**
   * The system shall calculate the sum of expenses and compare it against the user-defined monthly limit.
   * The dashboard must present spending by category in a dynamic pie or donut representation.
4. **Report Export:**
   * The system shall dynamically generate a CSV document compiling raw expense data and allow the user to download it securely through the browser.

## 3.2 Non-Functional Requirements
Non-functional requirements specify the operational criteria rather than specific behaviors.
1. **Security:** Endpoints interacting with personal financial data must return `401 Unauthorized` if a valid JWT is missing or tampered with.
2. **Reliability:** Firestore databases guarantee immense uptime, thereby minimizing data loss scenarios. The Java backend includes comprehensive exception handling designed to bounce back cleanly from connection drops.
3. **Usability:** The React interface must utilize responsive design paradigms, enabling the interface to stretch and configure optimally on both desktop monitors and smaller mobile viewports.
4. **Maintainability:** The codebase adheres to strict separation of concerns (Controllers, Services, Repositories), ensuring seamless maintainability and straightforward future feature additions.

## 3.3 Performance Requirements
1. **Response Time:** General API payloads (e.g., fetching monthly expenses) must resolve within 500ms to guarantee optimal dashboard rendering fluidity.
2. **Concurrency:** The application structure (stateless JWT paired with scalable Node/Tomcat architecture) should be able to process hundreds of requests concurrently without bottlenecks.
3. **Database Read/Writes:** By offloading complex index sorting to the high-performance in-memory sorting of Java Streams, horizontal Database connection limits and Index limitations are bypassed, yielding lower latency.

<div style="page-break-after: always"></div>

# CHAPTER 4: DESIGN & IMPLEMENTATION

## 4.1 Tools & Technologies
The execution of the Smart Personal Finance Tracker employs an array of specialized technical frameworks:
* **Backend Framework:** Java 17, Spring Boot 3.2.x (Spring Web, Spring Security, Spring Validation).
* **Frontend Framework:** React.js 18, utilizing Vite as the lightning-fast build tool.
* **Frontend Styling & Behavior:** CSS3. Dynamic UI components powered by `react-toastify` for notifications, and `axios` for HTTP fetches.
* **Database Management:** Firebase Firestore via Google Admin Cloud SDK.
* **Data Visualization:** Chart.js packaged with `react-chartjs-2`.
* **Exporting Mechanics:** OpenCSV library in Java. 

## 4.2 Module Explanation

### 4.2.1 Authentication Module
Located in `AuthController`, this module exposes `/api/auth/register` and `/api/auth/login`. It converts raw signup metadata into User records stored entirely within Firestore's `users` collection. It implements security via `JwtFilter`, blocking any unregistered users trying to probe the network. Upon success, the `AuthService` handles matching the user logic and returning the credentials envelope to the client interface.

### 4.2.2 Expense Module
Handled primarily by `ExpenseController` and `ExpenseRepository`. The `ExpenseRepository` fetches the Firestore Document Snapshot asynchronously using Google's `ApiFuture` threading model. Because calculating complex compound queries involving ordering on NoSQL systems introduces high complexity, the repository handles safe `.whereEqualTo("userId", currentUserId)` fetches and implements custom fast sorting algorithms within the Java backend logic ensuring stability.

### 4.2.3 Budget Module
The budget module permits users to enforce self-discipline via `/api/budgets`. Upon initialization in the React dashboard, the application maps the available budget parameters, aggregating the total sums tracked by the Expense module over the current calendar month. The mathematical difference is computed, triggering conditional UI color shifts (Green/Yellow/Red) in the frontend warning the user of potential overdraft situations.

### 4.2.4 Dashboard & Analytics Module
Rather than dumping raw numerical data to the screen, the Analytics module curates the information payload. The backend groups expenses by categorical labels, creating key-value JSON trees (`{"Food": 200, "Transport": 50}`). The React frontend catches this mapping, injecting it into Chart.js elements, thereby painting intuitive Doughnut Charts that visually articulate precisely where finances are leaking.

<div style="page-break-after: always"></div>

# CHAPTER 5: RESULT & DISCUSSION

## 5.1 Screens Explanation

1. **Authentication Screens (Login/Register):** 
   These gateways greet the user with a sleek, minimalist pane containing encrypted form controls. When successfully signed in, the local browser memory holds the token payload, automatically diverting the router directly into the primary interface.
   
2. **Analytics Dashboard:**
   The heart of the application. It aggregates all active financial metadata under the user's specific subject identity. The topmost segment features broad statistical summaries (Total Money Out, Budget Consumed). Below, the user sees dynamic graphs rendering categorical layouts. 

3. **Expense Management View:**
   A dedicated hub for raw transaction feeds. It features a modal component to "Add Expense", equipped with date-pickers and categorical dropdown menus mapped perfectly to the backend's validation DTOs. A chronological table renders underneath, containing controls allowing for instant record deletion.

4. **Data Portability Hub:**
   Accessible via action buttons, users can interact with the `ReportService`. Selecting "Download CSV" signals the backend Java environment to actively compile a raw ASCII data stream encompassing all stored documents, broadcasting it over the HTTP response in `text/csv` formatting directly resulting in a file download on the client’s machine.

## 5.2 Output Analysis
Testing execution over diverse scenarios demonstrates that the system robustly manages high-volume record generation without UI stuttering. Security audits show that attempting to use an outdated or structurally altered JWT immediately halts all data traffic, generating a `403 Forbidden` response and cleanly logging out the malicious or expired session. Storage inside Firestore mirrors the UI instantaneously; when a transaction is recorded, it commits effectively with timestamps tracking the sequence appropriately.

<div style="page-break-after: always"></div>

# CHAPTER 6: CONCLUSION

The **Smart Personal Finance Tracker** has effectively proven itself as a powerful, user-centric tool designed to combat poor financial surveillance. By synthesizing advanced enterprise-level technologies—Spring Boot, Java, React, and Firebase—a highly scalable, resilient, and responsive digital ledger has been achieved. 

The successful implementation of JWT-based stateless architecture circumvents the scalability issues inherent in session-based models. Furthermore, delegating Firebase to act as a localized NoSQL host bypasses traditional relational mapping overhead. The end result is a polished product that directly answers the core problem definition: empowering users to intuitively track, understand, and intelligently manage their personal money. This project exemplifies modern full-stack development procedures matching high-level theoretical concepts with practical software engineering applications.

<div style="page-break-after: always"></div>

# CHAPTER 7: FUTURE SCOPE

Although the current system is feature-rich, there are massive avenues for subsequent iteration:
1. **Plaid Integration:** Directly connecting user banking API feeds that would instantly import transactions, completely eliminating manual entry requirements.
2. **Machine Learning Predictive Analytics:** Observing the historical financial trajectories of a user across several fiscal quarters and applying regression models to forecast impending financial bottlenecks.
3. **Multi-Currency Ecosystems:** Building automated hooks into global Ex-Change rate APIs to convert expenses recorded abroad into a localized home-currency format automatically.
4. **Push Notifications:** Deploying service workers in the React progressive web app structure to buzz the user's device if they come dangerously close to breaching limits set in the Budget Module.
5. **Familial Hubs:** Creating shared ledger features enabling spouses or family members to merge their trackers and mutually manage collective household funds within synchronized sessions. 

<div style="page-break-after: always"></div>

# CHAPTER 8: REFERENCES

1. Walls, Craig. *Spring in Action, Sixth Edition*. Manning Publications, 2022.
2. Banks, Alex, and Porcello, Eve. *Learning React: Modern Patterns for Developing React Apps*. O'Reilly Media, 2020.
3. Google Developers. (2024). *Firebase Realtime and Cloud Firestore Official Documentation*. URL: https://firebase.google.com/docs
4. SpringSource. (2024). *Spring Security Reference Guide*. URL: https://spring.io/projects/spring-security
5. Official React Documentation. (2024). URL: https://react.dev/
6. Mozilla Developer Network (MDN). (2024). *Understanding Cross-Origin Resource Sharing (CORS)*. URL: https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS
7. JSON Web Tokens Organization. (2024). *JWT Methodologies and Standards*. URL: https://jwt.io/

</div>
