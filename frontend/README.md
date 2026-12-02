# Hospital Queue Management System

A full-stack hospital queue management system built using **Spring Boot, React, MySQL, and Spring Security**.

The system manages patient registration, doctor-wise queues, queue calling, patient completion, and a public waiting screen.

---

## 1. Project Overview

In a hospital, managing patients manually can cause:

- Long waiting times
- Confusion about queue numbers
- Difficulty tracking patient status
- Manual errors in queue management
- Lack of visibility for patients waiting outside consultation rooms

This project provides a digital queue management system where the front desk registers patients, the system automatically generates queue numbers, doctors manage their own queues, and patients can view the current queue through a public screen.

---

## 2. Key Features

### Front Desk

- Secure login
- Register new patients
- Select doctor
- Automatically generate queue number
- View today's patient history
- View patient status
- View registration, called, and completion timestamps

### Doctor

- Secure login
- View only their own patients
- View waiting patients
- Call the next patient
- View current patient
- Mark patient as completed
- Cannot access another doctor's queue

### Public Waiting Screen

- No login required
- Shows doctor name
- Shows currently called queue number
- Shows next three queue numbers
- Automatically refreshes
- Does not expose patient personal information

---

## 3. Technology Stack

### Backend

- Java 26
- Spring Boot 4.2
- Spring Security
- Spring Data JPA
- Maven
- JJWT

### Frontend

- React
- Vite
- Axios
- JavaScript
- CSS

### Database

- MySQL

### Development Tools

- IntelliJ IDEA
- Postman
- Git/GitHub

---

## 4. System Architecture

```text
                 React Frontend
                      |
                    Axios
                      |
                      v
             Spring Boot REST API
                      |
          +-----------+-----------+
          |                       |
          v                       v
   Spring Security          Service Layer
                                  |
                                  v
                           Repository Layer
                                  |
                                  v
                                MySQL
```

---

## 5. User Roles

### FRONT_DESK

Responsible for:

- Patient registration
- Doctor selection
- Viewing today's patient history

### DOCTOR

Responsible for:

- Viewing own queue
- Calling next patient
- Completing consultation

### PUBLIC

Used by patients in the waiting area.

No authentication is required.

Only queue information is displayed.

---

## 6. Queue Flow

```text
Patient Registration
        |
        v
Queue Number Generated
        |
        v
WAITING
        |
        v
Doctor Calls Patient
        |
        v
CALLED
        |
        v
Consultation Completed
        |
        v
DONE
```

Queue statuses:

```text
WAITING
CALLED
DONE
```

---

## 7. Queue Number Generation

Queue numbers are generated separately for each doctor and each day.

Example:

```text
Doctor Kumar - Today

Patient 1 -> Queue 1
Patient 2 -> Queue 2
Patient 3 -> Queue 3
Patient 4 -> Queue 4
```

The system uses a `QueueCounter` entity to maintain the last queue number.

A database pessimistic lock is used while updating the counter.

This prevents duplicate queue numbers when multiple front-desk users register patients at the same time.

Example:

```text
User A -> Queue 5
User B -> Queue 6
```

instead of both receiving Queue 5.

---

## 8. Security

Spring Security is used for authentication and authorization.

JWT is used for authenticated API requests.

After login:

```text
Username + Password
        |
        v
Spring Security
        |
        v
JWT Token
        |
        v
Frontend stores token
        |
        v
Token sent with API requests
```

Example:

```text
Authorization: Bearer <JWT_TOKEN>
```

---

## 9. Doctor Data Isolation

A doctor can access only their own queue.

For example:

```text
Doctor 1
   |
   +-- Patient A
   +-- Patient B

Doctor 2
   |
   +-- Patient C
   +-- Patient D
```

Doctor 1 cannot complete or manage Doctor 2's patients.

The backend validates the authenticated doctor's identity before queue operations.

---

## 10. Public Data Privacy

The public waiting screen does not display:

- Patient name
- Mobile number
- Age
- Patient ID
- Other personal information

Instead, it displays only queue-related information.

Example:

```text
Dr. Kumar

Current Number: 12

Next:
13
14
15
```

This prevents patient personal information from being exposed in the waiting area.

---

# 11. API Documentation

## Authentication

### Login

```text
POST /api/auth/login
```

Request:

```json
{
  "username": "frontdesk",
  "password": "front123"
}
```

Response:

```json
{
  "token": "JWT_TOKEN",
  "role": "FRONT_DESK"
}
```

---

# 12. Front Desk APIs

## Get Doctors

```text
GET /api/doctors
```

Used by the front desk to select a doctor during registration.

---

## Register Patient

```text
POST /api/patients
```

Example request:

```json
{
  "name": "Ravi",
  "age": 35,
  "mobile": "9876543210",
  "doctorId": 1
}
```

Example response:

```json
{
  "patientId": 1,
  "patientName": "Ravi",
  "age": 35,
  "mobile": "9876543210",
  "doctorName": "Dr. Kumar",
  "queueNumber": 1,
  "status": "WAITING"
}
```

---

## Patient History

```text
GET /api/patients/history?page=0&size=20
```

Returns today's registered patients with queue information and timestamps.

Example:

```text
Patient Name
Doctor
Queue Number
Status
Registered Time
Called Time
Completed Time
```

---

# 13. Doctor APIs

## Get My Queue

```text
GET /api/queues/my-queue
```

Returns the authenticated doctor's current waiting and called patients.

---

## Call Next Patient

```text
POST /api/queues/call-next
```

The system selects the earliest waiting patient.

Status changes:

```text
WAITING -> CALLED
```

The `calledAt` timestamp is recorded.

---

## Complete Patient

```text
POST /api/queues/{queueId}/done
```

Example:

```text
POST /api/queues/5/done
```

Status changes:

```text
CALLED -> DONE
```

The `completedAt` timestamp is recorded.

---

# 14. Public Queue API

## Get Public Queue

```text
GET /api/public/queue
```

This endpoint does not require login.

Example response:

```json
[
  {
    "doctorName": "Dr. Kumar",
    "currentNumber": 5,
    "nextNumbers": [
      6,
      7,
      8
    ]
  }
]
```

No patient personal information is returned.

---

# 15. Database Design

Main tables:

```text
users
doctors
patients
queues
queue_counters
```

Relationship:

```text
User
 |
 | One-to-One
 v
Doctor
 |
 | One-to-Many
 v
Patient
 |
 | One-to-Many
 v
Queue
```

`QueueCounter` maintains the daily queue number for each doctor.

---

# 16. Important Entities

## User

Stores login credentials and role.

```text
id
username
password
role
```

## Doctor

Stores doctor information and links to a login user.

```text
id
name
user_id
```

## Patient

Stores patient information and selected doctor.

```text
id
name
age
mobile
doctor_id
```

## Queue

Stores queue information and timestamps.

```text
id
queue_number
queue_date
patient_id
doctor_id
status
registered_at
called_at
completed_at
```

## QueueCounter

Stores the latest queue number for each doctor for each date.

```text
id
doctor_id
queue_date
last_number
```

---

# 17. Validation

Patient registration validates:

### Name

Cannot be empty.

### Age

Must be between:

```text
1 - 120
```

### Mobile

Must contain exactly 10 digits.

Example:

```text
9876543210
```

### Doctor

Doctor selection is mandatory.

---

# 18. Running the Backend

Navigate to the backend project:

```text
C:\Users\acer\IdeaProjects\hospital
```

Run:

```bash
mvn spring-boot:run
```

Backend runs on:

```text
http://localhost:8080
```

---

# 19. Running the Frontend

Navigate to:

```text
C:\Users\acer\IdeaProjects\hospital\frontend
```

Install dependencies:

```bash
npm install
```

Start React:

```bash
npm run dev
```

Frontend runs on:

```text
http://localhost:5173
```

---

# 20. Login Credentials

### Front Desk

```text
Username: frontdesk
Password: front123
```

### Doctor 1

```text
Username: doctor1
Password: doctor123
```

### Doctor 2

```text
Username: doctor2
Password: doctor123
```

---

# 21. Testing Flow

### Step 1

Login as:

```text
frontdesk
```

### Step 2

Register a patient.

### Step 3

Select doctor.

### Step 4

Verify automatically generated queue number.

### Step 5

Login as the corresponding doctor.

### Step 6

Check the waiting queue.

### Step 7

Click:

```text
Call Next
```

Patient status:

```text
WAITING -> CALLED
```

### Step 8

Complete the patient.

Patient status:

```text
CALLED -> DONE
```

### Step 9

Open public queue screen:

```text
http://localhost:5173/?screen=public
```

Verify that only queue information is displayed.

---

# 22. Security Test

Login as Doctor 1.

Verify:

```text
Doctor 1 -> Doctor 1 patients
```

Login as Doctor 2.

Verify:

```text
Doctor 2 -> Doctor 2 patients
```

Attempting to modify another doctor's queue should be rejected by the backend.

---

# 23. Project Highlights

The main technical highlights of this project are:

- JWT authentication
- Role-based access control
- Doctor-wise data isolation
- Automatic queue number generation
- Concurrency-safe queue counter
- Database pessimistic locking
- Patient status lifecycle
- Timestamp tracking
- Public queue display
- Public data privacy
- RESTful API architecture
- React frontend integration
- MySQL persistence
- Pagination support

---

# 24. Interview Explanation

### Problem

Hospitals can face long queues and confusion when patient registration and consultation order are managed manually.

### Solution

I developed a hospital queue management system that digitally handles patient registration, doctor-specific queues, patient calling, consultation completion, and public queue display.

### My Role

I worked on the Spring Boot backend, REST APIs, database integration, authentication, queue management logic, and React frontend integration.

### Important Technical Decision

For queue generation, I used a separate `QueueCounter` and database pessimistic locking.

This prevents duplicate queue numbers when multiple users register patients simultaneously.

### Security

I implemented JWT-based authentication and role-based access.

Doctors can access only their own queues, while the public screen exposes only queue information without patient personal data.

---

# 25. Future Enhancements

Possible future improvements:

- Tamil / English language support
- Browser voice announcement
- QR-based self check-in
- Estimated waiting time
- Patients-per-doctor-per-hour analytics
- Email/SMS notifications
- Deployment using cloud services
- Admin dashboard
- Appointment scheduling

---

# 26. Project Structure

```text
hospital/
│
├── src/
│   └── main/
│       └── java/
│           └── com/example/hospital/
│               ├── controller/
│               ├── dto/
│               ├── entity/
│               ├── repository/
│               ├── service/
│               └── security/
│
├── frontend/
│   └── src/
│       ├── pages/
│       ├── services/
│       ├── App.jsx
│       └── main.jsx
│
├── pom.xml
└── README.md
```

---

## 27. Conclusion

The Hospital Queue Management System provides a secure and scalable solution for managing hospital queues.

It reduces manual queue management, improves visibility for doctors and patients, protects patient information, and maintains an organized consultation workflow.