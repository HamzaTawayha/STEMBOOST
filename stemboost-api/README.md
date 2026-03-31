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

### **Design Patterns**
- ✅ **Strategy Pattern** - Pluggable matching algorithms for learner-mentor, learner-opportunity, learner-path matching
- ✅ **Repository Pattern** - Abstract data access layer
- ✅ **Service Layer Pattern** - Separate business logic from presentation
- ✅ **Dependency Injection** - Constructor injection throughout

### **SOLID Principles**
- ✅ **Single Responsibility** - Each class has one reason to change
- ✅ **Open/Closed** - Open for extension (new strategies), closed for modification
- ✅ **Liskov Substitution** - Strategy implementations are interchangeable
- ✅ **Interface Segregation** - Focused service interfaces
- ✅ **Dependency Inversion** - Controllers depend on service interfaces, not implementations

### **Rich Domain Model**
Domain entities contain **business logic**, not just data:
- `Learner.enrollInLearningPath()` - Manages bidirectional relationships
- `Mentor.canMentor(Learner)` - Business rule: accessibility training required
- `Opportunity.isActive()` - Temporal business logic
- `AccessibilityProfile.hasAnyRequirements()` - Aggregate queries

### **Encapsulation**
- Private fields with controlled access
- Validation in setters
- Unmodifiable collections returned from getters
- Business invariants maintained

📖 **See [OO_DESIGN.md](OO_DESIGN.md) for complete OO design documentation**

## Domain Model

### Core Entities

- **Learner** - Platform users seeking STEM education
  - Has one `AccessibilityProfile`
  - Can have multiple `LearningPaths`, `Mentors`, and `Opportunities`

- **AccessibilityProfile** - Stores accessibility requirements
  - Screen reader support
  - Keyboard navigation preferences
  - Audio descriptions
  - Tactile materials
  - Visual adjustments

- **Mentor** - Guides and supports learners
  - Can mentor multiple learners
  - Has specializations and expertise areas
  - Tracks accessibility training status

- **LearningPath** - Structured STEM skill development
  - Contains multiple assessments
  - Defines required skills
  - Specifies difficulty level and duration

- **Opportunity** - Work-based learning and career opportunities
  - Types: Job Exploration, Internship, Training, Work-Based Learning
  - Tracks accessibility support
  - Defines required skills

- **Assessment** - Progress tracking and evaluation
  - Types: Quiz, Project, Practical Exercise, Oral Presentation, Portfolio Review
  - Supports alternative accessible formats

## API Endpoints

### Learners
- `GET /api/learners` - Get all learners
- `GET /api/learners/{id}` - Get learner by ID
- `POST /api/learners` - Create new learner
- `PUT /api/learners/{id}` - Update learner
- `DELETE /api/learners/{id}` - Delete learner

### Mentors
- `GET /api/mentors` - Get all mentors
- `GET /api/mentors/{id}` - Get mentor by ID
- `GET /api/mentors/accessibility-trained` - Get accessibility-trained mentors
- `POST /api/mentors` - Create new mentor
- `PUT /api/mentors/{id}` - Update mentor
- `DELETE /api/mentors/{id}` - Delete mentor

### Learning Paths
- `GET /api/learning-paths` - Get all learning paths
- `GET /api/learning-paths/{id}` - Get learning path by ID
- `GET /api/learning-paths/difficulty/{level}` - Get paths by difficulty
- `POST /api/learning-paths` - Create new learning path
- `PUT /api/learning-paths/{id}` - Update learning path
- `DELETE /api/learning-paths/{id}` - Delete learning path

### Opportunities
- `GET /api/opportunities` - Get all opportunities
- `GET /api/opportunities/{id}` - Get opportunity by ID
- `GET /api/opportunities/accessible` - Get accessible opportunities
- `GET /api/opportunities/type/{type}` - Get opportunities by type
- `POST /api/opportunities` - Create new opportunity
- `PUT /api/opportunities/{id}` - Update opportunity
- `DELETE /api/opportunities/{id}` - Delete opportunity

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6+ (or use the Maven wrapper)

### Start the Server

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

### H2 Database Console

Access the H2 console at: `http://localhost:8080/api/h2-console`

- **JDBC URL**: `jdbc:h2:mem:stemboostdb`
- **Username**: `sa`
- **Password**: (leave blank)

## Development

### Building the Project
```bash
mvn clean install
```

### Running Tests
```bash
mvn test
```

### Package for Production
```bash
mvn clean package
```

The JAR file will be created in the `target/` directory.

## Configuration

Edit `src/main/resources/application.yml` to configure:
- Database connection
- Server port
- CORS settings
- JPA/Hibernate settings

## Accessibility-First Design

This API is built with accessibility as a core requirement:
- All entities support accessibility metadata
- Opportunities can be filtered by accessibility support
- Assessments support alternative formats
- Learner profiles include detailed accessibility requirements
- Mentors can be filtered by accessibility training

## Next Steps

1. Add authentication and authorization (Spring Security)
2. Implement service layer for business logic
3. Add comprehensive validation
4. Create DTOs for API responses
5. Add pagination and sorting
6. Implement advanced matching algorithms
7. Add file upload support for accessible resources
8. Integrate with external STEM job boards
9. Add email notifications
