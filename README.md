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

**H2 Database Console**: `http://localhost:8080/api/h2-console`

#### 2. Start the Frontend UI

In a separate terminal:

```bash
cd stemboost-ui
npm install
npm start
```

The application will be available at `http://localhost:4200/`

The frontend automatically connects to the backend API via CORS-enabled endpoints.

### Building for Production

To build the project for production:

```bash
npm run build
```

The build artifacts will be stored in the `dist/` directory.


## API Endpoints

All endpoints are prefixed with `/api`:

- **Learners**: `/api/learners` - Manage learner profiles and accessibility settings
- **Mentors**: `/api/mentors` - Manage mentors and their specializations
- **Learning Paths**: `/api/learning-paths` - STEM skill development paths
- **Opportunities**: `/api/opportunities` - Jobs, internships, and training programs

See `stemboost-api/README.md` for complete API documentation.

## Accessibility-First Features

- **Screen Reader Support** - Full keyboard navigation and ARIA labels
- **Accessibility Profiles** - Customizable per-learner requirements
- **Alternative Content Formats** - Audio descriptions, transcripts, tactile materials
- **Accessible Assessments** - Multiple format options for evaluations
- **Trained Mentors** - Filter for accessibility-trained mentors
- **Accessible Opportunities** - Filter work opportunities by accessibility support

## Development Commands

### Frontend (Angular)
- `ng generate component component-name` - Generate a new component
- `ng generate service service-name` - Generate a new service
- `ng build` - Build for production

### Backend (Spring Boot)
- `mvn clean install` - Build the project
- `mvn test` - Run tests
- `mvn clean package` - Package for production

## Learn More

- [Angular CLI Documentation](https://angular.dev/tools/cli)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [WCAG Accessibility Guidelines](https://www.w3.org/WAI/WCAG21/quickref/)
