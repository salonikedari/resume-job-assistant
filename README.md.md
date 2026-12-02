# Resume & Job Assistant – AI-Powered Resume Analysis

A Java Spring Boot REST API that compares an uploaded resume with a job description using Google Gemini AI. It extracts text from PDF resumes, stores resume and job information in PostgreSQL, and returns an analysis containing a match percentage, matching skills, missing skills, strengths, and improvement suggestions.

> **Project type:** Backend REST API (no frontend is included in the current source code).

## Table of Contents

- [Project Overview](#project-overview)
- [Objectives](#objectives)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Application Workflow](#application-workflow)
- [Architecture](#architecture)
- [Database Design](#database-design)
- [REST API Documentation](#rest-api-documentation)
- [Prerequisites](#prerequisites)
- [Installation and Setup](#installation-and-setup)
- [Running the Application](#running-the-application)
- [Project Structure](#project-structure)
- [Configuration and Security](#configuration-and-security)
- [Testing with Postman](#testing-with-postman)
- [Current Scope and Future Improvements](#current-scope-and-future-improvements)

## Project Overview

Job seekers may find it difficult to determine whether their resume reflects the skills and experience requested in a particular job description. This application provides an API-based way to review that alignment.

The user can upload a PDF resume and submit a job description. The application extracts the resume text with Apache PDFBox, stores the data in PostgreSQL through Spring Data JPA, and sends the resume text and job description to Google Gemini AI for analysis. The analysis response includes:

- Resume-to-job match percentage
- Skills found in both the resume and job description
- Important skills missing from the resume
- Relevant resume strengths
- Suggestions for improving the resume

Analysis results are saved so that previous analyses can be retrieved later.

## Objectives

- Build REST endpoints using Spring Boot.
- Accept PDF resume uploads and extract their text.
- Store resume and job-description data in a relational database.
- Integrate Google Gemini AI to analyze resume/job-description alignment.
- Persist and retrieve analysis history.
- Practice layered backend development using controllers, services, repositories, and JPA entities.

## Features

1. **PDF resume upload:** Accepts a PDF file through a multipart request and extracts its text using Apache PDFBox.
2. **Resume storage:** Stores the original filename, content type, and extracted resume text.
3. **Job description storage:** Stores the job title, company name, and description text.
4. **AI-powered analysis:** Uses Google Gemini to generate structured analysis data.
5. **Analysis history:** Saves the match percentage, matching skills, missing skills, strengths, suggestions, resume ID, job ID, and analysis timestamp.
6. **History retrieval:** Provides endpoints to retrieve all saved analyses or one analysis by its ID.
7. **Validation and exception handling:** Uses Jakarta Bean Validation for job-description fields and a global exception handler for not-found and validation errors.

## Technology Stack

| Technology | Use |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.1.1 | Application framework |
| Spring Web MVC | REST API endpoints |
| Spring Data JPA | Database access and repository layer |
| Hibernate | ORM implementation |
| PostgreSQL | Relational database |
| Google GenAI Java SDK | Gemini AI integration |
| Gemini model (`gemini-3.6-flash`) | Resume and job-description analysis in the current source |
| Apache PDFBox 3.0.6 | PDF text extraction |
| Jakarta Validation | Request validation |
| Maven | Build and dependency management |
| Postman | Suggested tool for API testing |

## Application Workflow

```mermaid
flowchart TD
    A[Client / Postman] --> B[ResumeController]
    A --> C[JobController]
    B --> D[ResumeService]
    D --> E[Apache PDFBox: extract PDF text]
    E --> F[ResumeRepository]
    C --> G[JobService]
    G --> H[JobRepository]
    F --> I[(PostgreSQL)]
    H --> I
    A --> J[AnalysisController]
    J --> K[AnalysisService]
    K --> F
    K --> H
    K --> L[GeminiService]
    L --> M[Google Gemini AI]
    M --> L
    L --> K
    K --> N[AnalysisHistoryRepository]
    N --> I
    K --> J
    J --> A
```

### Analysis sequence

1. Upload a PDF resume using `POST /api/resumes/upload`.
2. The application extracts text from the PDF and stores the resume record.
3. Create a job description using `POST /api/jobs`.
4. Use the returned resume ID and job ID to request an analysis.
5. `AnalysisService` loads both records and calls `GeminiService`.
6. Gemini returns structured analysis data, which is saved in the analysis-history table.
7. Retrieve saved results using the analysis-history endpoints.

## Architecture

The current application uses a layered Spring Boot structure:

- **Controller layer:** Receives HTTP requests and returns API responses.
- **Service layer:** Contains resume extraction, job saving, analysis orchestration, and Gemini integration logic.
- **Repository layer:** Uses Spring Data JPA repositories to read and write entities.
- **Entity/response layer:** Represents persisted data and analysis response objects.
- **Database:** PostgreSQL stores resumes, job descriptions, and analysis history.
- **External AI service:** Google Gemini generates the analysis content.

## Database Design

The following is a conceptual view based on the JPA entities in the source code. `resumeId` and `jobId` in `AnalysisHistory` are integer reference fields; the current code does not declare JPA relationship annotations such as `@ManyToOne` for them.

```mermaid
erDiagram
    RESUME {
        int id PK
        string fileName
        string fileType
        text resumeText
    }
    JOB_DESCRIPTION {
        int id PK
        string title
        string company
        text descriptionText
    }
    ANALYSIS_HISTORY {
        int id PK
        int resumeId
        int jobId
        int matchPercentage
        text matchingSkills
        text missingSkills
        text strengths
        text suggestions
        datetime analyzedAt
    }
    RESUME ||--o{ ANALYSIS_HISTORY : "resumeId (application reference)"
    JOB_DESCRIPTION ||--o{ ANALYSIS_HISTORY : "jobId (application reference)"
```

### Entity summary

| Entity | Stored information |
|---|---|
| `Resume` | ID, original filename, file content type, extracted resume text |
| `JobDescription` | ID, job title, company, job-description text |
| `AnalysisHistory` | Resume ID, job ID, match percentage, matching/missing skills, strengths, suggestions, analysis timestamp |

The exact physical table and column naming can depend on Hibernate's naming strategy and database configuration. Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update` in the current properties file.

## REST API Documentation

The application runs on port **7070** by default. The base URL for local testing is `http://localhost:7070`.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/resumes/upload` | Upload a PDF resume and extract its text |
| `POST` | `/api/resumes` | Save resume data supplied as JSON |
| `GET` | `/api/resumes` | Retrieve all stored resumes |
| `POST` | `/api/jobs` | Save a job description |
| `GET` | `/api/analysis?resumeId={id}&jobId={id}` | Return the combined resume and job-description text |
| `GET` | `/api/analysis/ai?resumeId={id}&jobId={id}` | Run Gemini analysis and save the result to history |
| `GET` | `/api/analysis/history` | Retrieve all saved analysis records |
| `GET` | `/api/analysis/history/{id}` | Retrieve one saved analysis by ID |
| `GET` | `/api/analysis/test-gemini` | Test the Gemini API connection |

### 1. Upload a PDF resume

**Request**

```http
POST /api/resumes/upload
Content-Type: multipart/form-data
```

In Postman, select **Body → form-data**, add a field named `file`, change its type to **File**, and choose a PDF.

Equivalent cURL request:

```bash
curl -X POST "http://localhost:7070/api/resumes/upload" \
  -F "file=@./sample-resume.pdf"
```

The response is a saved resume object containing fields such as `id`, `fileName`, `fileType`, and `resumeText`. The returned `id` is used in the analysis request.

### 2. Save a job description

**Request**

```http
POST /api/jobs
Content-Type: application/json
```

**Example request body**

```json
{
  "title": "Java Developer",
  "company": "Example Company",
  "descriptionText": "Required skills: Java, Spring Boot, REST APIs, SQL and PostgreSQL."
}
```

The `title`, `company`, and `descriptionText` fields are required by the current validation annotations. The response contains the saved job record and its generated ID.

### 3. Prepare the resume and job text

**Request**

```http
GET /api/analysis?resumeId=1&jobId=1
```

This endpoint returns the stored resume text and job-description text together. Replace the IDs with records that exist in your database.

### 4. Run AI analysis

**Request**

```http
GET /api/analysis/ai?resumeId=1&jobId=1
```

**Example response shape** (illustrative only; actual values are generated by Gemini):

```json
{
  "matchPercentage": 78,
  "matchingSkills": ["Java", "Spring Boot", "SQL"],
  "missingSkills": ["Docker"],
  "strengths": ["Relevant Java backend project experience"],
  "suggestions": ["Add measurable project outcomes where applicable"]
}
```

A successful AI analysis is also saved in the analysis history.

### 5. Retrieve analysis history

Retrieve all history:

```http
GET /api/analysis/history
```

Retrieve one record:

```http
GET /api/analysis/history/1
```

Replace `1` with the ID of an existing analysis-history record.

### 6. Test the Gemini connection

```http
GET /api/analysis/test-gemini
```

This endpoint asks the configured Gemini model to return a short connection-test message.

## Prerequisites

Install the following before running the application:

- JDK 17 or compatible Java installation
- PostgreSQL
- Maven (or use the included Maven Wrapper)
- A Google Gemini API key with access to the model configured in `GeminiService`
- Postman or another HTTP client for testing (optional)

## Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/salonikedari/resume-job-assistant.git
cd resume-job-assistant
```

### 2. Create the PostgreSQL database

Create a database named `resumeAssistant` in PostgreSQL, matching the JDBC URL in `application.properties`:

```sql
CREATE DATABASE "resumeAssistant";
```

The configured database username is `postgres`. Set the password using the `DB_PASSWORD` environment variable; do not put the real password in source control.

### 3. Configure environment variables

The application properties expect `DB_PASSWORD`. The Google GenAI Java client reads its API key from the environment; configure `GOOGLE_API_KEY` before starting the application.

**Windows PowerShell (current terminal session):**

```powershell
$env:DB_PASSWORD = "your_postgres_password"
$env:GOOGLE_API_KEY = "your_google_gemini_api_key"
```

**macOS / Linux (current terminal session):**

```bash
export DB_PASSWORD="your_postgres_password"
export GOOGLE_API_KEY="your_google_gemini_api_key"
```

Do not commit real credentials, `.env` files containing secrets, or screenshots showing API keys.

### 4. Check the application configuration

The current `src/main/resources/application.properties` configures:

- Database URL: `jdbc:postgresql://localhost:5432/resumeAssistant`
- Database username: `postgres`
- Database password: `${DB_PASSWORD}`
- Server port: `7070`
- Hibernate schema setting: `update`

If your local PostgreSQL setup uses a different port, database name, or username, update the corresponding configuration locally.

## Running the Application

From the project root, run the Maven Wrapper.

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

Alternatively, build the project:

```bash
./mvnw clean package
```

On Windows, use `.\mvnw.cmd clean package` in PowerShell. Once started, the API is available at `http://localhost:7070`.

## Project Structure

```text
resume-job-assistant/
├── .mvn/
│   └── wrapper/
├── src/
│   ├── main/
│   │   ├── java/com/jsp/resumeAssistant/
│   │   │   ├── controller/
│   │   │   │   ├── AnalysisController.java
│   │   │   │   ├── JobController.java
│   │   │   │   └── ResumeController.java
│   │   │   ├── entity/
│   │   │   │   ├── AnalysisHistory.java
│   │   │   │   ├── AnalysisHistoryResponse.java
│   │   │   │   ├── AnalysisResult.java
│   │   │   │   ├── JobDescription.java
│   │   │   │   └── Resume.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── Repository/
│   │   │   │   ├── AnalysisHistoryRepository.java
│   │   │   │   ├── JobRepository.java
│   │   │   │   └── ResumeRepository.java
│   │   │   ├── service/
│   │   │   │   ├── AnalysisService.java
│   │   │   │   ├── GeminiService.java
│   │   │   │   ├── JobService.java
│   │   │   │   └── ResumeService.java
│   │   │   └── ResumeAssistantApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/jsp/resumeAssistant/
│           └── ResumeAssistantApplicationTests.java
├── .gitignore
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Configuration and Security

- Keep database passwords and AI API keys outside the repository using environment variables.
- The current project uses `DB_PASSWORD` for the PostgreSQL password.
- Configure `GOOGLE_API_KEY` for the Google GenAI client.
- Do not upload real resumes or personal candidate information as public test data.
- Do not commit generated build output such as the `target/` directory.
- The current source does not implement user authentication/authorization. Do not describe the API as secured by login or JWT unless that functionality is added.

## Testing with Postman

A practical manual test sequence is:

1. Start PostgreSQL and the Spring Boot application.
2. Upload a PDF using `POST /api/resumes/upload` and note the returned resume ID.
3. Create a job using `POST /api/jobs` and note the returned job ID.
4. Call `GET /api/analysis?resumeId={resumeId}&jobId={jobId}` to confirm both records can be loaded.
5. Call `GET /api/analysis/ai?resumeId={resumeId}&jobId={jobId}` to run the Gemini analysis.
6. Call `GET /api/analysis/history` and `GET /api/analysis/history/{id}` to verify that the analysis was saved and can be retrieved.

For a recruiter-friendly repository, add real Postman screenshots under a `screenshots/` folder and link them here. Capture successful responses from your own running application, and hide private resume content, API keys, database credentials, and personal information.

Suggested screenshot filenames:

```text
screenshots/
├── resume-upload.png
├── job-description-created.png
├── ai-analysis-result.png
└── analysis-history.png
```

## Current Scope and Future Improvements

The following are potential improvements, not features claimed as implemented:

- Add a frontend for uploading resumes and viewing analysis results.
- Add authentication and authorization for individual users.
- Add stronger PDF validation, file-size limits, and clearer upload error responses.
- Add automated unit and integration tests for controllers and services.
- Add explicit database relationships between analysis history, resumes, and job descriptions.
- Add pagination and sorting for resume and analysis-history endpoints.
- Add a Postman collection with example requests that use environment variables.
- Review API design and consider using `POST` for operations that trigger AI analysis and create a history record.

---

**Author:** Saloni Kedari  
**GitHub:** [salonikedari](https://github.com/salonikedari)
