# Quick Start: Add Linear Algebra Course

## 🚀 Fastest Method (PowerShell)

```powershell
cd C:\Local_Git\STEMBOOST\stemboost-api
.\add-course.ps1 -Email "your-email@example.com" -Password "your-password"
```

This script will:
1. ✅ Login and get JWT token
2. ✅ Read the course JSON
3. ✅ Create the learning path with all 10 modules
4. ✅ Display confirmation with course details

---

## 📝 Manual Method (curl)

### Step 1: Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"your-email@example.com\",\"password\":\"your-password\"}"
```

Save the `token` from the response.

### Step 2: Create Course
```bash
curl -X POST http://localhost:8080/api/learning-paths \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d @linear-algebra-course.json
```

---

## 📂 Files Created

| File | Purpose |
|------|---------|
| `linear-algebra-course.json` | Complete course data with 10 modules |
| `add-course.ps1` | PowerShell script for easy course creation |
| `ADD_LINEAR_ALGEBRA_COURSE.md` | Detailed curl commands and troubleshooting |
| `CONTROLLER_REVIEW.md` | Controller review and recommendations |

---

## ✅ Controller Status

**All endpoints are working correctly:**
- ✅ POST /api/learning-paths - Create course
- ✅ GET /api/learning-paths - Get all courses
- ✅ GET /api/learning-paths/{id} - Get specific course
- ✅ GET /api/learning-paths/difficulty/Medium - Filter by difficulty
- ✅ PUT /api/learning-paths/{id} - Update course
- ✅ DELETE /api/learning-paths/{id} - Delete course

**Fixed Issues:**
- ✅ Type consistency (assessmentIds now String)
- ✅ Service update method handles courseGoals and durationWeeks
- ✅ Support for both "Intermediate" and "Medium" difficulty levels

---

## 🎯 What You'll Get

**Course Created:**
- **Title**: Foundations of Linear Algebra (Accessible STEAM Module)
- **Difficulty**: Medium
- **Duration**: 200 hours (6 weeks)
- **Modules**: 10 modules (20 hours each)
- **Skills**: 5 skills (Linear Algebra, Abstract Reasoning, etc.)
- **Prerequisites**: 2 prerequisites
- **Learning Outcomes**: 5 learning outcomes

**All modules included:**
1. Vectors and Linear Combinations
2. Vector Spaces and Subspaces
3. Linear Independence, Span, and Basis
4. Dimension and Coordinate Systems
5. Linear Transformations and Matrices
6. Kernel, Image, and Rank-Nullity Theorem
7. Eigenvalues and Eigenvectors
8. Orthogonality and Inner Products
9. Projections and Least Squares
10. Introduction to Matrix Factorizations (QR and SVD)

---

## 🔍 Verify Course Creation

### Check all courses:
```bash
curl -H "Authorization: Bearer YOUR_TOKEN" http://localhost:8080/api/learning-paths
```

### Check specific course:
```bash
curl -H "Authorization: Bearer YOUR_TOKEN" http://localhost:8080/api/learning-paths/1
```

### View in UI:
Navigate to: `http://localhost:4200/paths`

---

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| 401 Unauthorized | Token expired or invalid - login again |
| 403 Forbidden | User needs ROLE_LEARNER or ADMIN role |
| 400 Bad Request | Check JSON formatting in linear-algebra-course.json |
| Connection refused | Ensure API is running on port 8080 |

---

## 📚 Additional Documentation

- **Full curl commands**: See `ADD_LINEAR_ALGEBRA_COURSE.md`
- **Controller review**: See `CONTROLLER_REVIEW.md`
- **UI updates**: See `C:\Local_Git\STEMBOOST\stemboost-ui\UI_UPDATES_SUMMARY.md`
- **Data model**: See `DATA_MODEL_RELATIONSHIPS.md`
