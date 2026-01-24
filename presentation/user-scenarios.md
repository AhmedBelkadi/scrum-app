# User Scenarios and Test Data

## Overview

This document provides step-by-step scenarios for testing the application during the presentation. Each scenario includes example test data and expected outcomes.

---

## 🎭 User Roles

- **Product Owner (PO)**: `productowner@test.com` / `password123`
- **Scrum Master (SM)**: `scrummaster@test.com` / `password123`
- **Developer (DEV)**: `developer@test.com` / `password123`

---

## 📋 Scenario 1: Product Owner Workflow

### Step 1: Register and Login as Product Owner

```bash
# Register
POST /auth/register
{
  "email": "productowner@test.com",
  "password": "password123",
  "firstName": "Alice",
  "lastName": "ProductOwner",
  "role": "PRODUCT_OWNER"
}

# Login
POST /auth/login
{
  "email": "productowner@test.com",
  "password": "password123"
}
```

**Save the token** from the response for subsequent requests.

### Step 2: Create a Project

```bash
POST /projects
Authorization: Bearer <PO_TOKEN>
{
  "name": "E-Commerce Platform",
  "description": "Development of an online shopping platform",
  "startDate": "2026-01-01",
  "endDate": "2026-06-30",
  "sprintDurationDays": 14
}
```

**Expected Result**: 
- Project created with ID (e.g., `projectId: 1`)
- Creator automatically added as PROJECT_OWNER member
- Status: 201 Created

**Test Data**:
- Project ID: `1`
- Project Name: "E-Commerce Platform"

### Step 3: Create an Epic

```bash
POST /epics
Authorization: Bearer <PO_TOKEN>
{
  "title": "User Authentication",
  "description": "Complete authentication and authorization system"
}
```

**Expected Result**: Epic created with ID (e.g., `epicId: 1`)

**Test Data**:
- Epic ID: `1`
- Epic Title: "User Authentication"

### Step 4: Create Product Backlog

```bash
POST /product-backlogs
Authorization: Bearer <PO_TOKEN>
{
  "name": "E-Commerce Product Backlog",
  "projectId": 1
}
```

**Expected Result**: Product Backlog created (e.g., `productBacklogId: 1`)

**Test Data**:
- Product Backlog ID: `1`

### Step 5: Create User Stories

```bash
# User Story 1: Login Feature
POST /user-stories
Authorization: Bearer <PO_TOKEN>
{
  "title": "As a user, I want to login with email and password",
  "description": "Users should be able to authenticate using their credentials",
  "storyPoints": 5,
  "acceptanceCriteria": [
    "User can enter email and password",
    "System validates credentials",
    "User receives JWT token on success"
  ]
}

# User Story 2: Registration Feature
POST /user-stories
Authorization: Bearer <PO_TOKEN>
{
  "title": "As a new user, I want to register an account",
  "description": "New users should be able to create an account",
  "storyPoints": 8,
  "acceptanceCriteria": [
    "User can enter registration details",
    "System validates email uniqueness",
    "Password meets security requirements",
    "Confirmation email is sent"
  ]
}
```

**Expected Result**: 
- User Story 1 ID: `1` (5 story points)
- User Story 2 ID: `2` (8 story points)

**Test Data**:
- User Story 1 ID: `1`
- User Story 2 ID: `2`

### Step 6: Add User Stories to Product Backlog

```bash
POST /product-backlogs/1/user-stories
Authorization: Bearer <PO_TOKEN>
{
  "userStoryId": 1
}

POST /product-backlogs/1/user-stories
Authorization: Bearer <PO_TOKEN>
{
  "userStoryId": 2
}
```

**Expected Result**: Both user stories added to product backlog

### Step 7: Link Epic to User Story

```bash
POST /product-backlogs/1/user-stories/1/link-epic
Authorization: Bearer <PO_TOKEN>
{
  "epicId": 1,
  "userStoryId": 1
}
```

**Note**: The `userStoryId` in the request body is ignored (the path variable is used), but it's required by the API contract.

**Expected Result**: User Story 1 linked to Epic "User Authentication"

### Step 8: Prioritize User Story

```bash
PUT /product-backlogs/1/user-stories/1/prioritize
Authorization: Bearer <PO_TOKEN>
{
  "businessValue": 8,
  "effort": 5,
  "urgency": 7,
  "risk": 3,
  "hasDependencies": false,
  "moSCoW": "MUST_HAVE"
}
```

**Expected Result**: User Story 1 priority updated based on prioritization criteria

---

## 📋 Scenario 2: Scrum Master Workflow

### Step 1: Login as Scrum Master

```bash
POST /auth/login
{
  "email": "scrummaster@test.com",
  "password": "password123"
}
```

**Save the token** for subsequent requests.

### Step 2: Add Scrum Master to Project

*(Product Owner must do this first, or use existing member)*

```bash
POST /project-members
Authorization: Bearer <PO_TOKEN>
{
  "userId": <SCRUM_MASTER_USER_ID>,
  "projectId": 1,
  "role": "SCRUM_MASTER"
}
```

### Step 3: Create a Sprint

```bash
POST /sprint-backlogs
Authorization: Bearer <SM_TOKEN>
{
  "name": "Sprint 1 - Authentication",
  "startDate": "2026-01-15",
  "endDate": "2026-01-29",
  "projectId": 1
}
```

**Expected Result**: Sprint created (e.g., `sprintId: 1`)

**Test Data**:
- Sprint ID: `1`
- Sprint Name: "Sprint 1 - Authentication"

### Step 4: Add User Stories to Sprint

**Note**: To add an existing User Story to a Sprint, use the `move-to-sprint` endpoint:

```bash
PUT /user-stories/1/move-to-sprint
Authorization: Bearer <SM_TOKEN>
{
  "targetSprintId": 1
}
```

**Expected Result**: User Story 1 moved to Sprint 1

**Alternative**: The `POST /sprint-backlogs/{id}/user-stories` endpoint creates a NEW user story (requires `title`, `description`, `priority`), not for adding existing ones.

### Step 5: Start the Sprint

```bash
POST /sprint-backlogs/1/start
Authorization: Bearer <SM_TOKEN>
```

**Expected Result**: 
- Sprint status changes to ACTIVE
- Sprint can now track progress

**Business Rule**: Sprint must have at least one User Story before starting.

---

## 📋 Scenario 3: Developer Workflow

### Step 1: Login as Developer

```bash
POST /auth/login
{
  "email": "developer@test.com",
  "password": "password123"
}
```

**Save the token** for subsequent requests.

### Step 2: Add Developer to Project

*(Product Owner must do this first)*

```bash
POST /project-members
Authorization: Bearer <PO_TOKEN>
{
  "userId": <DEVELOPER_USER_ID>,
  "projectId": 1,
  "role": "DEVELOPER"
}
```

### Step 3: Create Tasks for User Story

```bash
# Task 1: Implement Login API
POST /tasks
Authorization: Bearer <DEV_TOKEN>
{
  "userStoryId": 1,
  "title": "Implement login endpoint",
  "description": "Create POST /auth/login endpoint with JWT generation"
}

# Task 2: Implement Password Validation
POST /tasks
Authorization: Bearer <DEV_TOKEN>
{
  "userStoryId": 1,
  "title": "Add password validation",
  "description": "Validate password strength and hash using BCrypt"
}

# Task 3: Write Unit Tests
POST /tasks
Authorization: Bearer <DEV_TOKEN>
{
  "userStoryId": 1,
  "title": "Write unit tests for login",
  "description": "Test login use case with various scenarios"
}
```

**Expected Result**: 
- Task 1 ID: `1`
- Task 2 ID: `2`
- Task 3 ID: `3`
- All tasks have status: TO_DO

**Test Data**:
- Task 1 ID: `1`
- Task 2 ID: `2`
- Task 3 ID: `3`

### Step 4: Assign Task to Developer

*(Only Scrum Master can do this)*

```bash
PUT /tasks/1/assign
Authorization: Bearer <SM_TOKEN>
{
  "userId": <DEVELOPER_USER_ID>
}
```

**Expected Result**: 
- Task 1 assigned to developer
- History entry created: "ASSIGN" action

### Step 5: Developer Updates Task Status

```bash
# Mark as IN_PROGRESS
PUT /tasks/1/status
Authorization: Bearer <DEV_TOKEN>
{
  "newStatus": "IN_PROGRESS"
}

# Mark as DONE
PUT /tasks/1/status
Authorization: Bearer <DEV_TOKEN>
{
  "newStatus": "DONE"
}
```

**Expected Result**: 
- Status changes: TO_DO → IN_PROGRESS → DONE
- History entries created for each change
- **Business Rule**: Cannot mark IN_PROGRESS without assignment

**Test**: Try to mark task 2 as IN_PROGRESS before assigning (should fail with 409).

### Step 6: View Task History

```bash
GET /tasks/1/history
Authorization: Bearer <DEV_TOKEN>
```

**Expected Result**: History shows:
1. CREATED action
2. ASSIGN action (when assigned)
3. UPDATE_STATUS action (when status changed to IN_PROGRESS)
4. UPDATE_STATUS action (when status changed to DONE)

---

## 📋 Scenario 4: Sprint Progress and Metrics

### Step 1: View Sprint Progress

```bash
GET /sprint-backlogs/1/progress
Authorization: Bearer <SM_TOKEN>
```

**Expected Result**: Shows:
- Total User Stories: 1
- Tasks by status (TO_DO, IN_PROGRESS, DONE)
- Completion percentage

### Step 2: View Burndown Chart

```bash
GET /sprint-backlogs/1/burndown
Authorization: Bearer <SM_TOKEN>
```

**Expected Result**: Returns burndown data:
- Total tasks
- Remaining tasks
- Ideal progress line
- Actual progress
- Days elapsed / remaining

### Step 3: Close Sprint (when all tasks done)

```bash
POST /sprint-backlogs/1/close
Authorization: Bearer <SM_TOKEN>
```

**Expected Result**: 
- Sprint status changes to CLOSED
- **Business Rule**: Can only close if all tasks are DONE

### Step 4: View Sprint History

```bash
GET /sprint-backlogs/history?projectId=1
Authorization: Bearer <SM_TOKEN>
```

**Expected Result**: List of all closed sprints with:
- Sprint name and dates
- User stories completed
- Story points completed
- Tasks completed

### Step 5: View Team Velocity

```bash
GET /sprint-backlogs/velocity?projectId=1
Authorization: Bearer <SM_TOKEN>
```

**Expected Result**: Velocity metrics:
- Average velocity (tasks per sprint)
- Average velocity (story points per sprint)
- Min/Max velocity
- Standard deviation
- Last sprint velocity

---

## 📋 Scenario 5: Complete Workflow Demo

### Quick Demo Flow (5 minutes)

1. **Product Owner** creates project → Auto-inscribed as member
2. **Product Owner** creates Product Backlog and User Stories
3. **Scrum Master** creates Sprint and adds User Stories
4. **Developer** creates Tasks for User Stories
5. **Scrum Master** assigns Tasks to Developer
6. **Developer** updates Task status (TO_DO → IN_PROGRESS → DONE)
7. **Scrum Master** views Burndown Chart
8. **Scrum Master** closes Sprint (when all tasks done)
9. **Scrum Master** views Velocity Metrics

---

## 🔑 Quick Reference: Test Data

### Users
- **Product Owner**: `productowner@test.com` (ID: varies)
- **Scrum Master**: `scrummaster@test.com` (ID: varies)
- **Developer**: `developer@test.com` (ID: varies)

### Example IDs (will vary in your database)
- Project ID: `1`
- Product Backlog ID: `1`
- Epic ID: `1`
- User Story 1 ID: `1` (Login feature)
- User Story 2 ID: `2` (Registration feature)
- Sprint ID: `1`
- Task 1 ID: `1`
- Task 2 ID: `2`
- Task 3 ID: `3`

---

## ⚠️ Important Notes for Presentation

1. **Authentication**: Always include `Authorization: Bearer <TOKEN>` header
2. **Project Membership**: Users must be project members to access resources
3. **Business Rules**: Demonstrate the rules (e.g., cannot mark task IN_PROGRESS without assignment)
4. **History Tracking**: Show that all changes are tracked automatically
5. **Error Handling**: Show proper error responses (409 for business rule violations)

---

## 🎯 Presentation Tips

1. **Start with Swagger UI**: Show the API documentation first
2. **Use Postman or Swagger**: Test endpoints interactively
3. **Show Business Rules**: Demonstrate what happens when rules are violated
4. **Show History**: Demonstrate audit trail functionality
5. **Show Metrics**: Display burndown chart and velocity data
6. **Explain Architecture**: Use the PlantUML diagram to explain Clean Architecture

---

## 📝 Sample cURL Commands

```bash
# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"productowner@test.com","password":"password123"}'

# Create Project (replace TOKEN)
curl -X POST http://localhost:8080/projects \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"name":"E-Commerce Platform","description":"Online shopping platform","startDate":"2026-01-01","endDate":"2026-06-30","sprintDurationDays":14}'
```

---

**Good luck with your presentation! 🚀**
