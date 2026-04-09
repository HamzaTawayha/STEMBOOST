# Add Linear Algebra Course to Database

## Prerequisites
1. Ensure the Spring Boot API is running on `http://localhost:8080`
2. You need a valid JWT token (login first)

---

## Step 1: Login to Get JWT Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"your-email@example.com\",\"password\":\"your-password\"}"
```

**Save the token from the response!** You'll need it for the next steps.

---

## Step 2: Create the Linear Algebra Learning Path

### Option A: Using the JSON file (Recommended)

```bash
curl -X POST http://localhost:8080/api/learning-paths \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" \
  -d @linear-algebra-course.json
```

### Option B: Inline JSON (Windows PowerShell)

```powershell
$token = "YOUR_JWT_TOKEN_HERE"

$body = @"
{
  "id": 1,
  "title": "Foundations of Linear Algebra (Accessible STEAM Module)",
  "description": "This course introduces the fundamental ideas of linear algebra with a strong emphasis on conceptual understanding and accessibility. The material is presented in a way that does not depend on visual intuition, but instead focuses on structure, relationships, and algebraic reasoning.",
  "difficultyLevel": "Medium",
  "estimatedDurationHours": 200,
  "durationWeeks": 6,
  "courseGoals": "Understand vectors and linear structure conceptually; Develop intuition for linear transformations; Interpret geometric ideas without reliance on visual diagrams; Build mathematical reasoning skills in an accessible format",
  "assessmentIds": [],
  "skills": [
    "Linear Algebra",
    "Abstract Reasoning",
    "Mathematical Proof",
    "Vector Spaces",
    "Matrix Theory"
  ],
  "prerequisites": [
    "Basic algebra (equations, arithmetic)",
    "No prior exposure to linear algebra required"
  ],
  "learningOutcomes": [
    "Describe vectors and vector spaces abstractly",
    "Explain linear independence and basis",
    "Interpret linear transformations and their properties",
    "Understand eigenvalues and basic structure of matrices",
    "Connect algebraic operations with geometric meaning"
  ],
  "modules": [
    {
      "id": "module-1",
      "title": "Vectors and Linear Combinations",
      "description": "Introduction to vectors as abstract objects and understanding linear combinations",
      "orderIndex": 1,
      "topics": [
        "Vector definition and notation",
        "Scalar multiplication",
        "Vector addition",
        "Linear combinations",
        "Geometric interpretation without visual dependence"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-2",
      "title": "Vector Spaces and Subspaces",
      "description": "Understanding the structure of vector spaces and identifying subspaces",
      "orderIndex": 2,
      "topics": [
        "Axioms of vector spaces",
        "Examples of vector spaces",
        "Subspace definition and properties",
        "Column space and null space"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-3",
      "title": "Linear Independence, Span, and Basis",
      "description": "Core concepts of linear independence and basis vectors",
      "orderIndex": 3,
      "topics": [
        "Linear independence definition",
        "Span of a set of vectors",
        "Basis and its properties",
        "Uniqueness of representation"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-4",
      "title": "Dimension and Coordinate Systems",
      "description": "Understanding dimension and coordinate representations",
      "orderIndex": 4,
      "topics": [
        "Dimension of a vector space",
        "Coordinate systems",
        "Change of basis",
        "Coordinate transformations"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-5",
      "title": "Linear Transformations and Matrices",
      "description": "Introduction to linear transformations and their matrix representations",
      "orderIndex": 5,
      "topics": [
        "Linear transformation definition",
        "Matrix representation",
        "Composition of transformations",
        "Invertible transformations"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-6",
      "title": "Kernel, Image, and Rank-Nullity Theorem",
      "description": "Understanding the fundamental theorem connecting kernel and image",
      "orderIndex": 6,
      "topics": [
        "Kernel (null space) definition",
        "Image (range) definition",
        "Rank-nullity theorem",
        "Applications and examples"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-7",
      "title": "Eigenvalues and Eigenvectors",
      "description": "Core concepts of eigenvalues and eigenvectors",
      "orderIndex": 7,
      "topics": [
        "Eigenvalue and eigenvector definition",
        "Characteristic polynomial",
        "Diagonalization",
        "Applications of eigenvalues"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-8",
      "title": "Orthogonality and Inner Products",
      "description": "Understanding orthogonality in abstract vector spaces",
      "orderIndex": 8,
      "topics": [
        "Inner product definition",
        "Orthogonality concept",
        "Orthonormal sets",
        "Gram-Schmidt process"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-9",
      "title": "Projections and Least Squares",
      "description": "Applications of orthogonality to projections and approximations",
      "orderIndex": 9,
      "topics": [
        "Orthogonal projection",
        "Least squares approximation",
        "Best fit solutions",
        "Applications"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    },
    {
      "id": "module-10",
      "title": "Introduction to Matrix Factorizations (QR and SVD)",
      "description": "Advanced matrix decompositions and their applications",
      "orderIndex": 10,
      "topics": [
        "QR factorization",
        "Singular Value Decomposition (SVD)",
        "Applications of factorizations",
        "Computational considerations"
      ],
      "learningOutcomes": [],
      "estimatedDurationHours": 20
    }
  ]
}
"@

Invoke-RestMethod -Uri "http://localhost:8080/api/learning-paths" `
  -Method POST `
  -Headers @{
    "Content-Type" = "application/json"
    "Authorization" = "Bearer $token"
  } `
  -Body $body
```

### Option C: Using Git Bash or WSL (Unix-style)

```bash
curl -X POST http://localhost:8080/api/learning-paths \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" \
  --data-binary @linear-algebra-course.json
```

---

## Step 3: Verify the Course Was Created

```bash
curl -X GET http://localhost:8080/api/learning-paths \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

Or get the specific course by ID:

```bash
curl -X GET http://localhost:8080/api/learning-paths/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

---

## Step 4: Filter by Difficulty Level

```bash
curl -X GET http://localhost:8080/api/learning-paths/difficulty/Medium \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

---

## Additional Operations

### Update the Course

```bash
curl -X PUT http://localhost:8080/api/learning-paths/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" \
  -d "{\"title\":\"Updated Title\",\"description\":\"Updated description\",\"difficultyLevel\":\"Medium\",\"estimatedDurationHours\":200}"
```

### Delete the Course

```bash
curl -X DELETE http://localhost:8080/api/learning-paths/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

### Add a Skill to the Course

```bash
curl -X POST http://localhost:8080/api/learning-paths/1/skills \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" \
  -d "\"New Skill\""
```

### Remove a Skill from the Course

```bash
curl -X DELETE http://localhost:8080/api/learning-paths/1/skills/Linear%20Algebra \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

---

## Troubleshooting

### Issue: "401 Unauthorized"
- **Solution**: Make sure you're using a valid JWT token from the login endpoint
- Check that the token hasn't expired (default: 24 hours)

### Issue: "403 Forbidden"
- **Solution**: Ensure your user has the correct role (ROLE_LEARNER or ADMIN)

### Issue: "400 Bad Request"
- **Solution**: Check your JSON formatting
- Ensure all required fields are present (title, description, difficultyLevel, estimatedDurationHours)

### Issue: MongoDB Connection Error
- **Solution**: Verify MongoDB is accessible at the URI in application.yml
- Check network connectivity to MongoDB Atlas

### Issue: "Field validation failed"
- **Solution**: Ensure:
  - `title` is not empty
  - `estimatedDurationHours` is not negative
  - `difficultyLevel` is valid (Beginner, Intermediate, Medium, Advanced)

---

## Expected Response

Successful creation should return:

```json
{
  "id": 1,
  "title": "Foundations of Linear Algebra (Accessible STEAM Module)",
  "description": "...",
  "difficultyLevel": "Medium",
  "estimatedDurationHours": 200,
  "durationWeeks": 6,
  "courseGoals": "...",
  "assessmentIds": [],
  "skills": [...],
  "prerequisites": [...],
  "learningOutcomes": [...],
  "modules": [...]
}
```

---

## Notes

1. **ID Generation**: MongoDB will auto-generate the `_id` field. The `id` field in the JSON is for reference.
2. **Modules**: All 10 modules will be created as part of the learning path
3. **Prerequisites & Outcomes**: These are stored as arrays and can be queried/filtered
4. **Difficulty Levels**: Supported values are "Beginner", "Intermediate", "Medium", "Advanced"
