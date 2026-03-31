# Object-Oriented Design Documentation

## Overview

The STEMBOOST backend is designed following **object-oriented principles** and **best practices** to ensure maintainability, extensibility, and testability. This document outlines the OO design patterns, principles, and architecture used throughout the system.

## Core OO Principles Applied

### 1. **Encapsulation**

All domain models encapsulate their data and behavior:

- **Private fields** with controlled access through getters/setters
- **Business logic** embedded within domain objects
- **Validation** in setters to maintain invariants
- **Unmodifiable collections** returned from getters to prevent external modification

**Example:**
```java
public class Learner {
    private String name;
    
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }
    
    public List<LearningPath> getLearningPaths() {
        return Collections.unmodifiableList(learningPaths);
    }
}
```

### 2. **Abstraction**

- **Service interfaces** define contracts separate from implementation
- **Strategy pattern** abstracts matching algorithms
- **Repository interfaces** abstract data access

**Example:**
```java
public interface LearnerService {
    List<Learner> getAllLearners();
    Learner createLearner(Learner learner);
    // ... other methods
}
```

### 3. **Inheritance & Polymorphism**

- **Strategy pattern** uses polymorphism for different matching algorithms
- All entities extend JPA's persistence capabilities
- Common behavior shared through interfaces

### 4. **Single Responsibility Principle (SRP)**

Each class has one reason to change:

- **Controllers**: Handle HTTP requests/responses
- **Services**: Contain business logic
- **Repositories**: Handle data persistence
- **Models**: Represent domain entities with their behavior
- **Strategies**: Implement specific matching algorithms

### 5. **Dependency Inversion Principle (DIP)**

- Controllers depend on **service interfaces**, not implementations
- Services depend on **repository interfaces**, not concrete implementations
- High-level modules don't depend on low-level modules

**Example:**
```java
public class LearnerController {
    private final LearnerService learnerService; // Interface, not implementation
    
    public LearnerController(LearnerService learnerService) {
        this.learnerService = learnerService;
    }
}
```

### 6. **Open/Closed Principle (OCP)**

- System is **open for extension** through new strategies, services
- **Closed for modification** - existing code doesn't need changes for new features

## Architecture Layers

### **Presentation Layer (Controllers)**

**Responsibility**: Handle HTTP requests, delegate to services, return responses

**OO Characteristics**:
- Depend on service interfaces (DIP)
- Single responsibility: HTTP handling only
- No business logic
- Constructor injection for dependencies

**Files**:
- `LearnerController.java`
- `MentorController.java`
- `LearningPathController.java`
- `OpportunityController.java`

### **Business Logic Layer (Services)**

**Responsibility**: Implement business rules, coordinate domain objects

**OO Characteristics**:
- Interface + Implementation pattern
- Transactional boundaries
- Domain logic orchestration
- Validation and error handling

**Files**:
- **Interfaces**: `service/LearnerService.java`, `service/MentorService.java`, etc.
- **Implementations**: `service/impl/LearnerServiceImpl.java`, etc.

### **Domain Layer (Models)**

**Responsibility**: Represent business entities with behavior

**OO Characteristics**:
- Rich domain models (not anemic)
- Business methods embedded in entities
- Bidirectional relationship management
- Validation in setters
- Proper equals/hashCode/toString

**Key Business Methods**:

**Learner**:
- `enrollInLearningPath(LearningPath)` - Manages bidirectional enrollment
- `assignMentor(Mentor)` - Ensures mentor can support learner
- `applyForOpportunity(Opportunity)` - Checks compatibility
- `requiresAccessibilitySupport()` - Business query method
- `isCompatibleWithOpportunity(Opportunity)` - Compatibility logic

**Mentor**:
- `canMentor(Learner)` - Checks accessibility training requirement
- `isAvailable(int)` - Capacity management
- `addSpecialization(String)` - Manages specializations
- `hasSpecialization(String)` - Query method

**LearningPath**:
- `addAssessment(Assessment)` - Manages composition
- `hasSkill(String)` - Skill query
- `isAdvanced()`, `isBeginner()` - Difficulty queries

**Opportunity**:
- `isActive()`, `isUpcoming()`, `isExpired()` - Temporal logic
- `requiresSkill(String)` - Skill requirement check
- `addApplicant(Learner)` - Application management

**AccessibilityProfile**:
- `hasAnyRequirements()` - Aggregate query
- `requiresVisualAccommodations()` - Specific requirement check
- `requiresAlternativeContent()` - Content requirement check

### **Data Access Layer (Repositories)**

**Responsibility**: Abstract database operations

**OO Characteristics**:
- Interface-based (Spring Data JPA)
- Query methods follow naming conventions
- No business logic

## Design Patterns Implemented

### 1. **Strategy Pattern** ⭐

**Purpose**: Encapsulate matching algorithms and make them interchangeable

**Implementation**:
```java
public interface MatchingStrategy<T, U> {
    List<U> findMatches(T entity, List<U> candidates);
    double calculateCompatibilityScore(T entity, U candidate);
}
```

**Concrete Strategies**:
- `LearnerMentorMatchingStrategy` - Matches learners to mentors based on accessibility needs, capacity, specializations
- `LearnerOpportunityMatchingStrategy` - Matches learners to opportunities based on accessibility support, active status
- `LearnerPathMatchingStrategy` - Matches learners to learning paths based on skill level, difficulty

**Benefits**:
- Easy to add new matching algorithms
- Algorithms can be tested independently
- Can swap strategies at runtime
- Follows Open/Closed Principle

### 2. **Repository Pattern**

**Purpose**: Abstract data persistence

**Implementation**: Spring Data JPA repositories

**Benefits**:
- Decouples business logic from data access
- Easy to mock for testing
- Can swap persistence mechanisms

### 3. **Dependency Injection Pattern**

**Purpose**: Invert control and manage dependencies

**Implementation**: Spring's `@Autowired` constructor injection

**Benefits**:
- Loose coupling
- Easy testing with mocks
- Centralized configuration

### 4. **Service Layer Pattern**

**Purpose**: Separate business logic from presentation

**Implementation**: Service interfaces + implementations

**Benefits**:
- Reusable business logic
- Transaction management
- Clear separation of concerns

## Domain Model Relationships

### **Bidirectional Relationship Management**

All bidirectional relationships are managed properly to maintain consistency:

```java
// Learner side
public void enrollInLearningPath(LearningPath learningPath) {
    if (!learningPaths.contains(learningPath)) {
        learningPaths.add(learningPath);
        learningPath.addLearner(this); // Maintain both sides
    }
}

// LearningPath side
public void addLearner(Learner learner) {
    if (learner != null && !learners.contains(learner)) {
        learners.add(learner);
    }
}
```

### **Composition vs Aggregation**

- **Composition**: `LearningPath` → `Assessment` (cascade delete)
- **Composition**: `Learner` → `AccessibilityProfile` (orphan removal)
- **Aggregation**: `Learner` ↔ `Mentor` (independent lifecycle)
- **Aggregation**: `Learner` ↔ `Opportunity` (independent lifecycle)

## Accessibility-First OO Design

The system embeds accessibility as a **first-class concern** in the domain model:

### **AccessibilityProfile** - Value Object Pattern

Encapsulates all accessibility requirements:
- Screen reader support
- Keyboard navigation
- Audio descriptions
- Tactile materials
- Visual adjustments

### **Business Rules Enforced in Domain**

```java
// Mentor must be accessibility-trained to mentor learners with accessibility needs
public boolean canMentor(Learner learner) {
    if (learner.requiresAccessibilitySupport() && !isTrainedInAccessibility()) {
        return false;
    }
    return true;
}

// Opportunity must support accessibility for learners who require it
public boolean isCompatibleWithOpportunity(Opportunity opportunity) {
    if (requiresAccessibilitySupport() && !opportunity.isAccessibilitySupported()) {
        return false;
    }
    return true;
}
```

## Testing Strategy

### **Unit Testing**

- **Domain Models**: Test business methods, validation, relationships
- **Services**: Test business logic with mocked repositories
- **Strategies**: Test matching algorithms independently

### **Integration Testing**

- **Controllers**: Test HTTP endpoints with mocked services
- **Services**: Test with real repositories and in-memory database

### **Testability Features**

- Constructor injection enables easy mocking
- Interfaces allow test doubles
- No static dependencies
- Clear separation of concerns

## Extension Points

### **Adding New Matching Algorithms**

1. Create new class implementing `MatchingStrategy<T, U>`
2. Annotate with `@Component`
3. Inject into service
4. No changes to existing code required ✅

### **Adding New Entity Types**

1. Create domain model with business methods
2. Create repository interface
3. Create service interface + implementation
4. Create controller
5. Existing code unaffected ✅

### **Adding New Business Rules**

1. Add methods to domain models
2. Update service layer if orchestration needed
3. Encapsulation ensures changes are localized ✅

## Best Practices Followed

**Constructor injection** over field injection  
**Final fields** for immutability where appropriate  
**Unmodifiable collections** returned from getters  
**Validation in setters** to maintain invariants  
**Business logic in domain models**, not services  
**Interfaces for abstraction** (services, repositories, strategies)  
**Proper equals/hashCode** based on business identity  
**Meaningful toString()** for debugging  
**Exception handling** with appropriate types  
**Transaction boundaries** at service layer  
**No anemic domain models** - rich with behavior  

## Comparison: Before vs After OO Refactoring

### **Before (Anemic Domain Model)**
```java
@Data
public class Learner {
    private Long id;
    private String name;
    private List<LearningPath> learningPaths;
    // Just getters/setters, no behavior
}

// Controller doing business logic
@PostMapping("/{learnerId}/paths/{pathId}")
public void enroll(@PathVariable Long learnerId, @PathVariable Long pathId) {
    Learner learner = repository.findById(learnerId).get();
    LearningPath path = pathRepository.findById(pathId).get();
    learner.getLearningPaths().add(path); // Direct manipulation
    repository.save(learner);
}
```

### **After (Rich Domain Model + Service Layer)**
```java
public class Learner {
    private List<LearningPath> learningPaths = new ArrayList<>();
    
    public void enrollInLearningPath(LearningPath learningPath) {
        if (learningPath == null) {
            throw new IllegalArgumentException("Learning path cannot be null");
        }
        if (!learningPaths.contains(learningPath)) {
            learningPaths.add(learningPath);
            learningPath.addLearner(this); // Bidirectional consistency
        }
    }
    
    public List<LearningPath> getLearningPaths() {
        return Collections.unmodifiableList(learningPaths); // Encapsulation
    }
}

// Service with business logic
@Service
public class LearnerServiceImpl implements LearnerService {
    public void enrollLearnerInPath(Long learnerId, Long pathId) {
        Learner learner = learnerRepository.findById(learnerId)
            .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        LearningPath path = learningPathRepository.findById(pathId)
            .orElseThrow(() -> new IllegalArgumentException("Learning path not found"));
        
        learner.enrollInLearningPath(path); // Domain method
        learnerRepository.save(learner);
    }
}

// Controller delegates to service
@PostMapping("/{learnerId}/learning-paths/{pathId}")
public ResponseEntity<Void> enrollInLearningPath(@PathVariable Long learnerId, @PathVariable Long pathId) {
    try {
        learnerService.enrollLearnerInPath(learnerId, pathId);
        return ResponseEntity.ok().build();
    } catch (IllegalArgumentException e) {
        return ResponseEntity.notFound().build();
    }
}
```

## Conclusion

The STEMBOOST backend demonstrates **professional object-oriented design** through:

1. **Rich domain models** with embedded business logic
2. **Clear separation of concerns** across layers
3. **SOLID principles** applied throughout
4. **Design patterns** used appropriately
5. **Accessibility-first** domain modeling
6. **Testable, maintainable, extensible** architecture

This design supports the mission of providing **inclusive STEM education** while maintaining **code quality** suitable for an OO programming course.
