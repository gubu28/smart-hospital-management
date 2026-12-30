# SMART HOSPITAL APPOINTMENT AND PATIENT MANAGEMENT SYSTEM
### 30-Day Industrial Internship Capstone Project
**Built with Java 17, Data Structures & Algorithms (DSA), MySQL 8, JDBC & Modern Web Architecture**

---

## 📌 Project Overview
The **Smart Hospital Appointment and Patient Management System** is an enterprise-grade multi-tier web application developed for hospital administrative optimization, dynamic emergency triage processing, real-time doctor availability management, diagnostic record keeping, and automated billing.

Unlike simple CRUD projects, this system integrates **Data Structures & Algorithms (DSA)** directly into core business workflows—using a min-heap `PriorityQueue` for dynamic emergency triage, `LinkedList` FIFO queues for standard consultation fairness, `HashMap` for $O(1)$ in-memory patient caching, and custom `Comparator` engines for multi-criteria doctor sorting.

---

## 🚀 Key Features

### 👨‍⚕️ Patient Portal
- **User Registration & Auth:** Secure account creation with PBKDF2/SHA-256 password hashing.
- **Specialist Doctor Search:** Filter doctors by department, specialization, experience, and fee using binary search and custom sorting algorithms.
- **Interactive Appointment Booking:** Select date/time slots with real-time double-booking collision prevention.
- **Dynamic Triage Priority Selection:** Choose between `NORMAL` (FIFO queue), `URGENT`, `EMERGENCY`, or `CRITICAL` (Heap Triage Queue).
- **Medical & Financial Records:** Inspect diagnostic history, treatment notes, printable digital prescriptions, and pay bills via simulated UPI, Card, or Cash gateways.

### 🩺 Doctor Portal
- **Real-Time Priority Queue Engine:** Dispatch next patient automatically from the `PriorityQueue` Min-Heap (CRITICAL > EMERGENCY > URGENT > NORMAL).
- **Duty Schedule Management:** Add and update daily consultation availability time slots.
- **Diagnostic Console:** Record clinical diagnoses, symptoms, treatment plans, and digital prescriptions upon completing appointments.

### 🛡️ Admin Command Center
- **Hospital Analytics Dashboard:** Real-time metrics on total patients, doctors, today's appointments, emergency cases, and revenue.
- **Doctor & Department Control:** Comprehensive directory and performance metrics.
- **Financial & Departmental Reports:** Grouped revenue metrics, appointment volume analysis, and historical logs.
- **System Audit Trail:** Immutable log of all user registrations, logins, appointments, and payments.

---

## 🛠️ Technology Stack

| Layer | Technology / Pattern |
| :--- | :--- |
| **Language & Runtime** | Java 17 (Pure Core Java, Generics, OOP, Multithreading) |
| **Data Structures & Algorithms** | PriorityQueue (Heap Triage), LinkedList (FIFO Queue), HashMap/HashSet (O(1) Cache), Binary Search, Custom Comparators |
| **Database & ORM** | MySQL 8.0 (3NF Relational Design), H2 Embedded DB Fallback |
| **Data Access Layer** | JDBC PreparedStatement DAO Pattern (100% SQL Injection Protection) |
| **Application Server** | Java Built-in Lightweight HTTP Server (`com.sun.net.httpserver`) |
| **Frontend UI** | HTML5, Vanilla CSS3 (Glassmorphism & CSS Variables), JavaScript (Fetch API + Async/Await) |

---

## 🏗️ Project Package Architecture

```
e:\hospital management\src
├── com
│   └── hospital
│       ├── MainApplication.java          # Bootstrapper & Built-in HTTP Server
│       ├── config/                       # Properties & Connection Config
│       ├── controller/                   # HTTP REST Controllers (Auth, Patient, Doctor, Appointment, Billing, Admin)
│       ├── dao/ & dao.impl/              # JDBC DAO Interfaces & Implementations (11 Data Entities)
│       ├── dsa/                          # Core DSA Engines (PriorityQueue Triage, FIFO Queue, HashMap Cache, Binary Search)
│       ├── exception/                    # Custom Exception Hierarchy
│       ├── model/                        # Domain POJO Entities (12 Models)
│       ├── security/                     # SHA-256 Hashing, Session Tokens, RBAC Interceptor
│       ├── service/ & service.impl/      # Service Layer & ACID Transaction Managers
│       ├── test/                         # Automated Integration Test Suite (10 Test Cases)
│       └── util/                         # DB Connection Factory, Date/Time & Validation Utils
```

---

## 💻 Installation & Execution

### Prerequisites
- **Java Development Kit (JDK 17 or higher)**
- **MySQL 8.0 Server** (Optional: Automated embedded fallback initializes automatically if MySQL is offline)

### Step 1: Clone Repository & Setup
```bash
git clone https://github.com/your-username/smart-hospital-management.git
cd smart-hospital-management
```

### Step 2: Database Setup (MySQL 8)
Run `sql/schema.sql` followed by `sql/seed_data.sql` in MySQL Workbench or CLI:
```sql
SOURCE sql/schema.sql;
SOURCE sql/seed_data.sql;
```

### Step 3: Compile & Launch Application
```powershell
# Compile Java source code
javac -cp "lib/*" -d bin (Get-ChildItem -Path "src" -Recurse -Filter "*.java").FullName

# Run Automated Test Suite (10/10 Test Cases)
java -cp "bin;lib/*" com.hospital.test.SystemIntegrationTest

# Launch Web Server on http://localhost:8080
java -cp "bin;lib/*" com.hospital.MainApplication
```

### Step 4: Access Web Portal
Open your browser and navigate to: **`http://localhost:8080`**

#### Default Demo Credentials:
- **Admin Portal:** `admin@hospital.com` | Password: `Password@123`
- **Doctor Portal:** `dr.robert@hospital.com` | Password: `Password@123`
- **Patient Portal:** `john.doe@gmail.com` | Password: `Password@123`

---

## 🧪 Testing Results
The project includes a 100% automated integration test suite (`SystemIntegrationTest`):
- ✅ `TC-01`: Password Hashing Integrity (SHA-256 with Salt)
- ✅ `TC-02`: Patient Registration & Session Token Generation
- ✅ `TC-03`: Doctor Search & Custom Comparator Sorting
- ✅ `TC-04`: Emergency Triage PriorityQueue Heap Ordering
- ✅ `TC-05`: Normal FIFO Queue Fairness
- ✅ `TC-06`: Double Booking Slot Collision Prevention
- ✅ `TC-07`: Medical Record & Diagnosis Completion
- ✅ `TC-08`: Billing Fee Math & Payment Settlement
- ✅ `TC-09`: SQL Injection Parameterization Defense
- ✅ `TC-10`: Patient Cache Manager $O(1)$ Lookup

---
*Developed as a 30-Day Capstone Industrial Internship Project.*
