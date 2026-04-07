# STEMBOOST API

Backend REST API for the STEMBOOST platform - an inclusive, personalized STEM training and mentorship platform.

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA** - Data persistence
- **Lombok** - Reduces boilerplate code
- **Maven** - Dependency management

## Project Structure

```
stemboost-api/
├── src/main/java/com/stemboost/
│   ├── StemboostApplication.java          # Main application entry point
│   ├── config/
│   │   └── WebConfig.java                 # CORS and web configuration
│   ├── model/                             # Domain entities (Rich Domain Model)
│   │   ├── Learner.java
│   │   ├── Mentor.java
│   │   ├── LearningPath.java
│   │   ├── Opportunity.java
│   │   ├── Assessment.java
│   │   └── AccessibilityProfile.java
│   ├── repository/                        # Data access layer (Repository Pattern)
│   │   ├── LearnerRepository.java
│   │   ├── MentorRepository.java
│   │   ├── LearningPathRepository.java
│   │   ├── OpportunityRepository.java
│   │   └── AssessmentRepository.java
│   ├── service/                           # Business logic layer (Service Pattern)
│   │   ├── LearnerService.java            # Interface
│   │   ├── MentorService.java
│   │   ├── LearningPathService.java
│   │   ├── OpportunityService.java
│   │   ├── impl/                          # Service implementations
│   │   │   ├── LearnerServiceImpl.java
│   │   │   ├── MentorServiceImpl.java
│   │   │   ├── LearningPathServiceImpl.java
│   │   │   └── OpportunityServiceImpl.java
│   │   └── matching/                      # Strategy Pattern for matching
│   │       ├── MatchingStrategy.java
│   │       ├── LearnerMentorMatchingStrategy.java
│   │       ├── LearnerOpportunityMatchingStrategy.java
│   │       └── LearnerPathMatchingStrategy.java
│   └── controller/                        # REST API endpoints (Presentation Layer)
│       ├── LearnerController.java
│       ├── MentorController.java
│       ├── LearningPathController.java
│       └── OpportunityController.java
├── src/main/resources/
│   └── application.yml                    # Application configuration
└── OO_DESIGN.md                           # Object-Oriented Design Documentation
```

## Object-Oriented Design

This backend follows **professional OO design principles** suitable for an Object-Oriented Programming course:

📖 **See [OO_DESIGN.md](OO_DESIGN.md) for complete OO design documentation**

## Running the Application

### Start the Server

### Building the Project
```bash
mvn clean install
```

Using Maven:
```bash
cd stemboost-api
mvn spring-boot:run
```

Using Maven Wrapper (if Maven not installed):
```bash
cd stemboost-api
./mvnw spring-boot:run    # Linux/Mac
mvnw.cmd spring-boot:run  # Windows
```

The API will be available at: `http://localhost:8080/api`

### Running Tests
```bash
mvn test
```

The JAR file will be created in the `target/` directory.

## Accessibility-First Design

This API is built with accessibility as a core requirement:
- All entities support accessibility metadata
- Opportunities can be filtered by accessibility support
- Assessments support alternative formats
- Learner profiles include detailed accessibility requirements
- Mentors can be filtered by accessibility training
