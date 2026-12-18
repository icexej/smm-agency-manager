# SMM Agency Manager

Final project for the OOP course: a web application on **Spring Boot** for managing a small SMM (social media marketing) agency.

**Repository:** https://github.com/icexej/smm-agency-manager

## Domain

An SMM agency has **departments**, **employees** of three kinds and **client projects**:

| Employee type | What they do | Salary bonus |
|---|---|---|
| Social Media Manager | runs client accounts on a platform | $2 per 1,000 followers (max $800) |
| Content Creator | makes Reels, photos, texts | $30 per weekly piece of content |
| Targetologist | runs paid ads | 3% of the ad budget + $20 per conversion point |

Every employee also gets **+5% of the base salary per year of experience** (up to 10 years).

- A **department** has many employees (**1:N**).
- An **employee** works on many **projects**, and a project has a team of many employees (**N:M**, join table `project_members`).
- An employee sends **requests** to the admin (equipment, day off, budget…), the admin approves or rejects them (**1:N**).

### Two user flows

**Employee (client flow, `/me`)**: log in, see salary breakdown, own projects and teammates, send / cancel requests, see the admin's answer, change password.

**Admin (management flow, `/admin`)**: dashboard with payroll statistics, CRUD for employees (search, filter, sort), departments and projects, assign people to project teams, approve / reject requests.

### Business rules (service layer)

- Email must be unique and valid; base salary > 0; password ≥ 4 characters.
- A department that still has employees cannot be deleted.
- A completed project is read-only (no edits, no team changes); a new project cannot have a deadline in the past; a team has at most 8 people.
- An employee can have at most 5 pending requests and can cancel only their own pending ones.
- Only pending requests can be processed; rejecting requires a comment.

## Screenshots

### Employee cabinet

| Login | Salary, projects and requests |
|---|---|
| ![Login](docs/screenshots/login.jpg) | ![Employee cabinet](docs/screenshots/employee-cabinet.jpg) |

| Project page and team |
|---|
| ![Employee project](docs/screenshots/employee-project.jpg) |

### Admin panel

| Dashboard | Employees sorted by salary |
|---|---|
| ![Admin dashboard](docs/screenshots/admin-dashboard.jpg) | ![Employees](docs/screenshots/admin-employees.jpg) |

| Project team | Requests |
|---|---|
| ![Project team](docs/screenshots/admin-project-team.jpg) | ![Requests](docs/screenshots/admin-requests.jpg) |

### Validation and business rules

| Validation errors | Department with employees cannot be deleted |
|---|---|
| ![Validation](docs/screenshots/validation-errors.jpg) | ![Business rule](docs/screenshots/business-rule.jpg) |

## Tech stack

- Java 21+, Spring Boot 4.2 (Spring MVC, Thymeleaf)
- **JdbcTemplate** (`spring-boot-starter-jdbc`) for persistence
- **H2** relational database (in-memory) with `schema.sql` and `data.sql`
- Maven Wrapper (no Maven installation needed)

## Architecture

```
com.smmagency
├── model          domain classes (OOP): BaseEntity, Employee (abstract) → SocialMediaManager / ContentCreator / Targetologist,
│                  Department, Project, EmployeeRequest, enums, Payable interface, EmployeeFactory
├── repository     CRUD interfaces (CrudRepository<T, ID> + one per entity)
│   └── jdbc       JdbcTemplate implementations with RowMappers
├── service        business logic, validation, @Transactional; AuthService
├── exception      AppException → NotFoundException, ValidationException, BusinessRuleException, AuthenticationFailedException
├── auth           SessionUser stored in the HTTP session
└── web            controllers (admin + employee), EmployeeForm, AuthInterceptor, GlobalControllerAdvice (@ControllerAdvice)
```

Request flow: **Controller → Service → Repository (interface) → JdbcTemplate → H2**.
All dependencies are injected through **constructors** (Spring IoC / DI); controllers know only services, services know only repository interfaces.

### UML class diagram

![UML class diagram](docs/uml-class-diagram.png)

- **Inheritance:** `BaseEntity` → `Employee` → `SocialMediaManager`, `ContentCreator`, `Targetologist`
- **Realization:** `Employee` implements `Payable` and `Comparable<Employee>`
- **Aggregation 1:N:** a `Department` has many employees
- **Association N:M:** a `Project` has many members, an employee works on many projects
- **Association 1:N:** an `Employee` sends many `EmployeeRequest`s
- **Dependency:** `EmployeeFactory` creates the right `Employee` subclass for a `Role`

### OOP and patterns in the code

| Concept | Where |
|---|---|
| Encapsulation | private fields + getters/setters, read-only lists (`getProjects()` returns an unmodifiable list) |
| Inheritance | `BaseEntity` → `Employee` → 3 subclasses; `AppException` hierarchy |
| Abstraction | abstract `Employee`, `Payable` interface, repository interfaces |
| Polymorphism | `roleBonus()` / `getSpecialization()` overridden in each subclass, `calculateSalary()` called on `Employee` |
| Object methods | `equals` / `hashCode` in `BaseEntity`, `toString` in every entity, `compareTo` in `Employee` |
| Template Method | `Employee.calculateSalary()` is `final` and calls the abstract `roleBonus()` |
| Factory | `EmployeeFactory.create(Role)` builds the right subclass from a database row or a form |
| Repository | `CrudRepository<T, ID>` interfaces + `Jdbc*Repository` implementations |
| Single-table inheritance | one `employees` table with a `role` discriminator column |

## How to run

Requirements: **JDK 21 or newer**.

```bash
mvn spring-boot:run
```

or, without Maven installed:

```bash
./mvnw spring-boot:run
```

Open http://localhost:8080

| Account | Email | Password |
|---|---|---|
| Admin | `admin@smm.kg` | `admin123` |
| Employee | `aigerim@smm.kg` (or any other from `data.sql`) | `1234` |

The database is created from `schema.sql` and filled from `data.sql` on every start.
H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:smmagency`, user `sa`, empty password).

Run the tests:

```bash
./mvnw test
```

## Endpoints

### Public

| Method | URL | Description |
|---|---|---|
| GET | `/` | Redirects to the right cabinet or to login |
| GET | `/login` | Login page |
| POST | `/login` | Log in (`email`, `password`) |
| POST | `/logout` | Log out |

### Employee cabinet (`/me`, employees only)

| Method | URL | Description |
|---|---|---|
| GET | `/me` | Profile, salary breakdown, projects, requests |
| GET | `/me/projects/{id}` | Project details and team (only own projects) |
| POST | `/me/requests` | Send a request (`title`, `description`, `priority`) |
| POST | `/me/requests/{id}/cancel` | Cancel own pending request |
| POST | `/me/password` | Change password |

### Admin panel (`/admin`, admin only)

| Method | URL | Description |
|---|---|---|
| GET | `/admin` | Dashboard: counters, payroll by role, top earners, pending requests |
| GET | `/admin/employees` | List with search `q`, filters `role`, `departmentId`, `sort` (`name`/`salary`/`experience`) |
| GET | `/admin/employees/new` | New employee form |
| POST | `/admin/employees` | Create employee |
| GET | `/admin/employees/{id}` | Employee details, salary, projects |
| GET | `/admin/employees/{id}/edit` | Edit form |
| POST | `/admin/employees/{id}` | Update employee |
| POST | `/admin/employees/{id}/delete` | Delete employee |
| GET | `/admin/departments` | List of departments |
| GET | `/admin/departments/new` | New department form |
| POST | `/admin/departments` | Create department |
| GET | `/admin/departments/{id}` | Edit department + its employees |
| POST | `/admin/departments/{id}` | Update department |
| POST | `/admin/departments/{id}/delete` | Delete department (only if empty) |
| GET | `/admin/projects` | List of projects, filter `status` |
| GET | `/admin/projects/new` | New project form |
| POST | `/admin/projects` | Create project |
| GET | `/admin/projects/{id}` | Project details and team |
| GET | `/admin/projects/{id}/edit` | Edit form |
| POST | `/admin/projects/{id}` | Update project |
| POST | `/admin/projects/{id}/delete` | Delete project |
| POST | `/admin/projects/{id}/members` | Add employee to team (`employeeId`) |
| POST | `/admin/projects/{id}/members/{employeeId}/remove` | Remove employee from team |
| GET | `/admin/requests` | All requests, filter `status` |
| POST | `/admin/requests/{id}/approve` | Approve (`comment` optional) |
| POST | `/admin/requests/{id}/reject` | Reject (`comment` required) |

## Database

`src/main/resources/schema.sql`: tables `departments`, `employees`, `projects`, `project_members`, `employee_requests` with primary keys, foreign keys (`ON DELETE CASCADE` for memberships and requests), `UNIQUE` and `CHECK` constraints.

`src/main/resources/data.sql`: 3 departments, 7 employees, 4 projects, 11 team memberships, 5 requests.

## Author

Alymbekova Aisulu, COMCIF-25, Ala-Too International University
