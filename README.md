# **Virtual Scroll Access System (VSAS) – T18-06**

> **Sprint 3 Deliverable – Feature Expansion + Testing + CI/CD Integration**

---

## Project Overview

The **Virtual Scroll Access System (VASS)** is a command-line Java application designed for managing digital
scrolls.
It supports **user management,** and **scroll management**, developed
using **Agile Scrum** and **CI/CD** practices.

This sprint focuses on:
- Expanding **scroll management**
- Introducing **log management**
- Improving **test coverage (> 75%)**
- Strengthening **CI/CD pipelines**

---

## Team Members & Scrum Roles

| Role              | Member   | Responsibilities                                | 
|-------------------|----------|-------------------------------------------------|
| **Product Owner** | hlau0093 | Feature prioritization, testing, documentation  |
| **Scrum Master**  | wzha0623 | UI, Scroll management, documentation            |
| **Developer 1**   | leji0293 | User management, Log management, documentation  |
| **Developer 2**   | swin6102 | Testing, documentation                          |

---

## Version Control Overview

This repository is the **blessed** repository managed via the **Integration-Manager (IM)** workflow. Each member
developed features in their personal forks and created branch-based development environments for their feature. Regular
merges into the main branch were performed only after peer review by the Integration Manager to maintain a stable build.

---

## Core Features

### User Management
- Register, login, logout and infomation update
- Security-question verification
- Role-based access: **User**, **Guest**, **Admin**
- Admin functions: add/delete users, view usage stats, download logs
- Password hashing (bcrypt or equivalent)

### Scroll Management
- Preview, download, upload, edit, and remove scrolls
- View and filter scroll list by ID/uploader/date
- Guest users can browse only 

### Testing & Coverage
- JUnit 5 black-box tests
- Continuous testing via Jenkins

### CI/CD & Tooling
- **Gradle** for build automation
- **Jenkins** for continuous integration
- **JaCoCo** for coverage analysis
- **GitHub** (Integration-Manager workflow)

---

## Installation & Setup

1. **Clone the repository**
    ```bash
   $ git clone https://github.sydney.edu.au/SOFT2412-COMP9412-2025s2/A2-T18-06.git
   $ cd A3-T18-06
    ```
2. **Build the project**
    ```bash
    $ ./gradlew build
   ```

3. **Run automated tests + generate coverage report**
    ```bash
   $ ./gradlew test jacocoTestReport
    ```
   Report location:
    ```bash
   app/build/reports/jacoco/test/html/indes.html
    ```

---

## Running the Application

```bash
$ java -jar app/build/libs/app.jar
```


When launched, the CLI displays:
```
====================================
   Virtual Scroll Access System (VSAS)
====================================

Main Menu
1. Login
2. Register
3. Guest
4. Forgot Password
5. Exit
Select an option: 
```
---

## Quick Start

1. Open a terminal and navigate to the project root - the folder that contains the 'build.gradle'
2. Use the following Gradle commands:

``` bash
$ ./gradlew build
$ java -jar app/build/libs/app.jar
```

---
## Tech Stack

| Category        | Tools               |
|-----------------|---------------------|
| Language        | Java 8+             |
| Build           | Gradle              |
| Testing         | JUnit 5, JaCoCo     |
| CI/CD           | Jenkins             |
| Version Control | Git + GitHub        |
| Data Storage    | JSON files          |

---

## Sprint Tags / Releases

| Sprint       | Tag              | Highlights                                    |
|--------------|------------------|-----------------------------------------------|
| Sprint 1     | v.1.0-sprint1    | Basic user management + UI + basic testing    |
| Sprint 2     | v.2.0-sprint2    | Scroll management + user management + testing |
| **Sprint 3** | **v3.0-sprint3** | Scroll management + log management + testing  |


---

## Contributing Workflow

1. Create a branch:
```bash
git checkout -b feature/<feature-name>
```

2. Commit changes:
```bash
git commit -m "feat: implement <feature>"
```

3. Push to origin:
```bash
git push origin feature/<feature-name>
```

4. Integration Manager reviews & merges to main

---

## License / Course Context

This repository is part of University of Sydney SOFT2412/COMP9412 Agile Software Development Practices.\
All content is for educational use only.

---