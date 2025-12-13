CHRONOS – JOB SCHEDULER SYSTEM
=============================

Chronos is a backend job scheduling system built using Spring Boot, Quartz, and MySQL.
It allows users to create, manage, and execute scheduled jobs with authentication and
authorization support.

------------------------------------------------------------
FEATURES IMPLEMENTED
------------------------------------------------------------

1) AUTHENTICATION & AUTHORIZATION
- User registration
- User login using JWT authentication
- Role-based users (USER / ADMIN)
- Secure APIs using Spring Security

2) JOB SCHEDULING
- Create one-time scheduled jobs
- Execute jobs at a specific date and time
- Job execution powered by Quartz Scheduler
- Jobs stored and managed using MySQL

3) JOB MANAGEMENT APIs
- Create job
- List jobs (user can see only their jobs)
- Get job details
- Cancel job
- Reschedule job

4) SAMPLE JOB IMPLEMENTATION
- Addition Job
- Adds two numbers (a + b) at the scheduled time
- Payload-driven execution
- Execution verified via application logs

5) TESTING
- Unit tests using JUnit
- Integration tests using Spring Boot Test
- Quartz + Database integration tested

------------------------------------------------------------
TECH STACK
------------------------------------------------------------

- Java 17
- Spring Boot
- Spring Security (JWT)
- Quartz Scheduler
- MySQL
- JPA / Hibernate
- Lombok
- Gradle
- JUnit

------------------------------------------------------------
PROJECT STRUCTURE
------------------------------------------------------------

src
 ├── main
 │   ├── java/com/ilamaran/chronos
 │   │   ├── auth        → Authentication & JWT
 │   │   ├── job         → Job scheduling & Quartz logic
 │   │   ├── config      → Security & application config
 │   │   └── ui          → UI controllers (Thymeleaf)
 │   └── resources
 │       └── templates   → login, register, home pages
 │
 └── test
     └── java/com/ilamaran/chronos
         ├── unit tests
         └── integration tests

------------------------------------------------------------
AUTHENTICATION APIs
------------------------------------------------------------

Register User:
POST /auth/register

Login:
POST /auth/login
Returns JWT token.

------------------------------------------------------------
JOB APIs
------------------------------------------------------------

Create Job:
POST /api/jobs
Authorization: Bearer <token>

List Jobs:
GET /api/jobs
Authorization: Bearer <token>

Get Job:
GET /api/jobs/{id}
Authorization: Bearer <token>

Cancel Job:
DELETE /api/jobs/{id}
Authorization: Bearer <token>

Reschedule Job:
PUT /api/jobs/{id}/reschedule
Authorization: Bearer <token>

Request Body:
{
  "scheduledAt": "2025-12-13T18:30"
}

------------------------------------------------------------
ADDITION JOB – SAMPLE PAYLOAD
------------------------------------------------------------

{
  "jobName": "addition",
  "jobDescription": "Adds two numbers",
  "payload": "{\"a\":10,\"b\":20}",
  "scheduledAt": "2025-12-13T17:10"
}

At execution time, logs show:
ADDITION JOB [id]: 10 + 20 = 30

------------------------------------------------------------
UI ENDPOINTS
------------------------------------------------------------

Login Page:
http://localhost:8080/login

Register Page:
http://localhost:8080/register

Home Page (after login):
http://localhost:8080/home

------------------------------------------------------------
RUNNING TESTS
------------------------------------------------------------

Command:
./gradlew test

------------------------------------------------------------
RUNNING THE APPLICATION
------------------------------------------------------------

1) Start MySQL and create database:
   chronos_db

2) Update database credentials in application.yaml

3) Run application:
   ./gradlew bootRun

4) Application URL:
   http://localhost:8080

------------------------------------------------------------
NOTES & FUTURE ENHANCEMENTS
------------------------------------------------------------

- Cron-based recurring jobs
- Job execution history
- Retry and failure handling
- Admin dashboard
- UI-based job creation and rescheduling
- Notifications on job failure

------------------------------------------------------------
AUTHOR
------------------------------------------------------------

Name: Ilamaran (Ilaa)
Role: Senior Software Engineer
Project: Chronos – Job Scheduler System

------------------------------------------------------------
END OF FILE
------------------------------------------------------------
