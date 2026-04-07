# STEMBOOST

An inclusive, personalized STEM training and mentorship platform designed to provide equitable access to STEM education and workforce readiness, especially for learners who are blind or have low vision.

## Mission

STEM fields are expanding rapidly, yet many learners remain excluded due to accessibility barriers. STEMBOOST addresses this by providing:

- **STEM Job Exploration Counseling** - Career pathway identification
- **Post-Secondary STEM Education Counseling** - Academic and vocational guidance
- **STEM Workplace Readiness Training** - Professional skills development
- **Work-Based Learning** - Hands-on experience through internships and projects

## Architecture

**Full-stack application with separated frontend and backend:**

- **Frontend**: Angular with SCSS (modern SPA with accessibility-first design)
- **Backend**: Spring Boot REST API (Java 17)
- **Database**: H2 (development) / PostgreSQL (production)

## Project Structure

- `stemboost-ui/` - Angular front-end application
- `stemboost-api/` - Spring Boot REST API backend

## Prerequisites

### Frontend
- Node.js (v18 or higher recommended)
- npm (comes with Node.js)

### Backend
- Java 17 or higher
- Maven 3.6+ (or use included Maven wrapper)

## Getting Started

### Running the Full Application

You need to run both the backend API and frontend UI.

#### 1. Start the Backend API

```bash
cd stemboost-api
mvn spring-boot:run
```

The API will be available at `http://localhost:8080/api`

#### 2. Start the Frontend UI

In a separate terminal:

```bash
cd stemboost-ui
npm install
npm start
```

The application will be available at `http://localhost:4200/`

The frontend automatically connects to the backend API via CORS-enabled endpoints.

## Accessibility-First Features

- **Screen Reader Support** - Full keyboard navigation and ARIA labels
- **Accessibility Profiles** - Customizable per-learner requirements
- **Alternative Content Formats** - Audio descriptions, transcripts, tactile materials
- **Accessible Assessments** - Multiple format options for evaluations
- **Trained Mentors** - Filter for accessibility-trained mentors
- **Accessible Opportunities** - Filter work opportunities by accessibility support

## Extra resources to help for developing

- [Angular CLI Documentation](https://angular.dev/tools/cli)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [WCAG Accessibility Guidelines](https://www.w3.org/WAI/WCAG21/quickref/)
