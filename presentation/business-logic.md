# Scrum Application - Business Logic Documentation

## Problem Statement

The application addresses the need for **agile project management** following the Scrum methodology. It enables teams to:

- Organize work into **Projects** with defined timelines
- Break down features into **User Stories** with clear acceptance criteria
- Plan work in time-boxed iterations called **Sprints**
- Track progress through **Tasks** assigned to team members
- Monitor team performance using **Burndown Charts** and **Velocity Metrics**

---

## Core Business Concepts

### Project

A **Project** represents a software development initiative with:

- **Timeline**: Start date, end date, and sprint duration (default: 14 days)
- **Status**: PLANNED, ACTIVE, COMPLETED, CANCELLED
- **Auto-inscription**: The creator is automatically added as a PRODUCT_OWNER member

**Business Rule**: A project must have a valid date range (start date before end date).

---

### Product Backlog

The **Product Backlog** is the prioritized list of all features and requirements for a project:

- Contains **User Stories** ordered by priority
- Managed by the **Product Owner**
- Stories can be linked to **Epics** (large features)

---

### User Story

A **User Story** represents a feature from the user's perspective:

- **Components**: Title, description, priority (story points), acceptance criteria
- **Status**: TO_DO, IN_PROGRESS, DONE
- **Business Rules**:
  - Can only be marked DONE when all its tasks are DONE
  - Cannot be moved back to IN_PROGRESS once DONE
- **Relationships**: Belongs to a Product Backlog, can be linked to an Epic, can be moved to a Sprint

---

### Task

A **Task** represents a concrete work item within a User Story:

- **Status**: TO_DO, IN_PROGRESS, DONE
- **Assignment**: Can be assigned to a Developer
- **Business Rules**:
  - Must be associated with a User Story
  - Cannot be marked IN_PROGRESS unless assigned to a user
  - Cannot be marked DONE unless it is IN_PROGRESS
  - Cannot revert to TO_DO once progressed
- **History Tracking**: All status changes and assignments are automatically recorded

---

### Sprint

A **Sprint** is a time-boxed iteration (typically 2 weeks) where the team works on selected User Stories:

- **Status**: PLANNED, ACTIVE, CLOSED
- **Business Rules**:
  - Cannot start without at least one User Story
  - Can only start if status is PLANNED
  - Can only close if status is ACTIVE
  - Cannot close unless all User Stories have all Tasks DONE
- **Metrics**: Tracks progress through burndown charts and calculates team velocity

---

### Epic

An **Epic** represents a large feature that can be broken down into multiple User Stories:

- Used for high-level feature grouping
- Multiple User Stories can be linked to the same Epic

---

## User Roles and Permissions

### Product Owner (PRODUCT_OWNER)

**Responsibilities**:
- Create and manage Projects
- Create and prioritize User Stories in the Product Backlog
- Create and manage Epics
- Add team members to projects

---

### Scrum Master (SCRUM_MASTER)

**Responsibilities**:
- Create and manage Sprints
- Start and close Sprints
- Add User Stories to Sprints
- Assign tasks to developers
- Monitor sprint progress and burndown charts

---

### Developer (DEVELOPER)

**Responsibilities**:
- Create Tasks for User Stories
- Update task status (TO_DO → IN_PROGRESS → DONE)
- View assigned tasks and project information

---

## Key Business Rules

### Task Lifecycle

1. **Creation**: Task is created with status TO_DO, must be linked to a User Story
2. **Assignment**: Task is assigned to a Developer (by Scrum Master only)
3. **In Progress**: Developer marks task as IN_PROGRESS (only if assigned)
4. **Completion**: Developer marks task as DONE (only if IN_PROGRESS)

**Constraint**: A task cannot skip states or go backwards in the lifecycle.

---

### Sprint Lifecycle

1. **Planning**: Sprint created with status PLANNED, User Stories added
2. **Start**: Scrum Master starts sprint (status → ACTIVE)
3. **Execution**: Team works on tasks, progress tracked via burndown chart
4. **Closure**: Scrum Master closes sprint (only if all tasks are DONE, status → CLOSED)

---

### Project Membership

- Users must be **members** of a project to access its resources
- Project creator is **automatically** added as a member with PRODUCT_OWNER role
- Only SCRUM_MASTER or PRODUCT_OWNER can add/remove members
- All task operations require project membership verification

---

## History and Audit

The application tracks changes for:

- **Task History**: Records status changes, assignments, and field modifications
- **User Story History**: Records updates, status changes, and sprint movements

This provides full traceability of all changes with timestamps and user information.

---

## Metrics and Analytics

### Burndown Chart

Shows sprint progress over time:
- Tracks remaining tasks vs. ideal progress
- Calculates completion percentage
- Helps identify if sprint is on track

### Velocity Metrics

Measures team performance:
- Average velocity (tasks completed per sprint)
- Story points completed per sprint
- Standard deviation for predictability
- Helps with future sprint planning

---

## Summary

The application implements a complete Scrum workflow:

1. **Product Owner** creates project and manages Product Backlog
2. **Team** breaks User Stories into Tasks
3. **Scrum Master** plans and manages Sprints
4. **Developers** execute tasks and update status
5. **System** tracks progress and calculates metrics
6. **History** provides full audit trail

All operations respect business rules ensuring data integrity and proper workflow progression.
