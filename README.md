# **Virtual Scroll Access System (VSAS) - T18-06**

## Team Members - Sprint 0 Responsibilities

| Role          | Member   |
|---------------|----------|
| Product Owner | hlau0093 |
| Scrum Master  | wzha0623 |
| Developer1    | leji0293 |
| Developer2    | swin6102 |

## Version Control Overview

This repository is the **blessed** repository managed via the **Integration-Manager (IM)** workflow. Each member developed features in their personal forks and created branch-based development environments for their feature. Regular merges into the main branch were performed only after peer review by the Integration Manager to maintain a stable build. 


## Project Overview

**VSAS (Virtual Scroll Access System)** provides account and user management for scroll access.This version focuses on secure sign-in flows, options of roles with corresponding permissions.

### Core Capabilities

-   **User registration, login, logout, reset password, security question**
-   **Guest access (limited permissions)**
-   **Admin features (basic user management)**
-   **JSON data persistence**

## Quick Start

1.  Open a terminal and navigate to the project root - the folder that contains the 'build.gradle'
2.  Use the following Gradle commands:

``` bash
$ gradle build    # Build project
$ gradle run      # Run application
#OR
$ gradle run --console=plain    # For neat formatting purpose 
$ gradle test     # Run tests
```