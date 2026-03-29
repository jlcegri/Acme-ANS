<div align="center">

<img src='src/main/resources/META-INF/resources/images/logo.png'>

# Acme AirNav Solutions (Acme-ANS)

**A web information system for managing charter-flight airport operations**

![Java](https://img.shields.io/badge/Java-21-informational)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![MariaDB](https://img.shields.io/badge/Database-MariaDB-003545)
![WAR](https://img.shields.io/badge/Packaging-WAR-success)
![Academic](https://img.shields.io/badge/Context-Academic-orange)

</div>

> **Note:** This repository is a mirrored snapshot of the project. The full development history is preserved separately. See [Full Development History](#full-development-history).

---

## Table of Contents

- [Overview](#overview)
- [Main Features](#main-features)
- [Project Structure](#project-structure)
- [Technology Stack](#technology-stack)
- [Dependencies and Required Tools](#dependencies-and-required-tools)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Getting Started](#getting-started)
- [Testing](#testing)
- [Data and UI Resources](#data-and-ui-resources)
- [Reports](#reports)
- [Full Development History](#full-development-history)
- [Contributors](#contributors)
- [License](#license)

---

## Overview

**Acme AirNav Solutions (Acme ANS)** is an academic software engineering project focused on the development of a **Web Information System (WIS)** for airport logistics in the context of **charter flights**.

The platform is designed to support key operational workflows such as:

- Flight scheduling and leg planning
- Booking and passenger management
- Crew assignment and activity tracking
- Incident and claim handling
- Aircraft maintenance management

This repository corresponds to the **C2 iteration** of the project and follows the typical structure of **Acme framework-based** applications used in university software engineering projects.

---

## Main Features

The project is organised around several functional roles and business domains:

### Manager
- Flight management
- Flight leg planning

### Customer
- Booking management
- Booking records
- Passenger management

### Assistance Agent
- Claim handling
- Tracking log management

### Flight Crew Member
- Flight assignments
- Activity log management

### Technician
- Maintenance records
- Maintenance tasks
- Operational task handling

### Shared / Platform Areas
- Authentication-related flows
- Administrative features
- Validation resources
- Sample and initial data population

---

## Project Structure

```text
Acme-ANS/
├── dependencies/                        # Local framework files and auxiliary setup resources
│   ├── Acme-Framework-25.6.0/
│   ├── Scrapbook/
│   │   ├── Acme-Eclipse-Preferences.epf
│   │   ├── create-database.sql
│   │   ├── create-users.sql
│   │   ├── drop-database.sql
│   │   ├── drop-users.sql
│   │   └── Sample-Data.xlsx
│   └── pom-25.6.0.xml
├── reports/                             # Academic deliverables and iteration reports
│   ├── C1/
│   └── C2/
├── src/
│   ├── main/
│   │   ├── java/acme/
│   │   │   ├── components/
│   │   │   ├── constraints/
│   │   │   ├── datatypes/
│   │   │   ├── entities/
│   │   │   ├── features/
│   │   │   └── realms/
│   │   └── resources/
│   │       ├── WEB-INF/
│   │       │   ├── data/
│   │       │   ├── tags/
│   │       │   └── views/
│   │       ├── application.properties
│   │       ├── platform-development.properties
│   │       ├── platform-production.properties
│   │       ├── platform-testing.properties
│   │       ├── task-application.properties
│   │       ├── task-populator.properties
│   │       └── task-tester.properties
│   └── test/
│       ├── java/
│       └── resources/
├── pom.xml
├── CHANGELOG.txt
├── CONTRIBUTORS.txt
└── LICENSE.txt
```

> The project expects the required local framework files and auxiliary resources to be available under the `dependencies/` directory.

---

## Technology Stack

- **Java 21** for the application logic
- **Maven** for project and dependency management
- **WAR packaging** for web application deployment
- **MariaDB** as the relational database backend
- **Spring-based configuration** through `.properties` files
- **Server-side views** under `WEB-INF/views`
- **Acme framework** as the base academic platform

---

## Dependencies and Required Tools

### Bundled local dependencies

This project relies on a set of local resources that should be stored in the `dependencies/` directory:

- **`Acme-Framework-25.6.0/`**  
  Required framework used by the project.

- **`Scrapbook/`**  
  Auxiliary setup resources, including:
  - Eclipse preferences (`Acme-Eclipse-Preferences.epf`)
  - database creation and deletion scripts
  - database user management scripts
  - sample data spreadsheet (`Sample-Data.xlsx`)

- **`pom-25.6.0.xml`**  
  Required Maven parent/build file used by the project setup.

### External software required

The following software is required to build, run, or support development of the project, but is **not included in this repository**:

#### Required software
- **JDK 21.0.4**
- **MariaDB 11.4.3**
- **GeckoDriver**
- **Hibernate**
- **Lombok**

#### Recommended development tools
- **Eclipse** (recommended IDE)
- **DBeaver** (recommended for database management)
- **CSVed / CSV Editor**
- **SonarLint**

> Some tools are runtime or build requirements, while others are strongly recommended to simplify database setup, data editing, code quality checks, and workspace configuration.

---

## Prerequisites

Before running the project, make sure you have:

- A working **Java 21** development environment
- **Maven** installed and available from the command line
- A running **MariaDB** instance
- The required local resources available under `dependencies/`
- The **Acme parent framework** available in the expected workspace structure

> **Important**  
> This repository references a parent POM through a relative path. That means it is **not a fully standalone Maven project** and is expected to be executed within the broader Acme framework setup.

---

## Configuration

The repository already includes separate configuration files for:

- **Development**: `platform-development.properties`
- **Testing**: `platform-testing.properties`
- **Production**: `platform-production.properties`

### Default local database settings

Development and testing configurations are prepared to use **MariaDB on localhost** with default credentials similar to:

```properties
username = acme-user
password = ACME-Us3r-P@ssw0rd
```

If your local environment is different, update the datasource settings accordingly.

### Default ports

The repository defines separate ports for the main application and auxiliary tasks:

- **Application**: `8080`
- **Populator**: `8081`
- **Tester**: `8082`

---

## Getting Started

Because this project depends on the Acme framework workspace, the exact startup flow may vary slightly depending on your local setup. A typical local workflow is the following:

### 1. Clone the repository

```bash
git clone https://github.com/jlcegri/Acme-ANS.git
```

### 2. Prepare the local `dependencies/` directory

Make sure the following resources are available locally:

- `Acme-Framework-25.6.0`
- `Scrapbook`
- `pom-25.6.0.xml`

### 3. Configure MariaDB

Use the SQL scripts provided in `dependencies/Scrapbook/` to create the database and users required by the project.

### 4. Import the project into Eclipse

Import the repository into Eclipse and apply the provided workspace preferences if needed using:

```text
dependencies/Scrapbook/Acme-Eclipse-Preferences.epf
```

### 5. Verify the Maven and framework setup

Make sure the parent POM and Acme framework paths can be resolved correctly from your local workspace.

### 6. Build the project

```bash
mvn clean package
```

### 7. Run the application

Run the application using the Acme framework launcher, your IDE run configurations, or the deployment mechanism used in your course setup.

---

## Testing

The project includes a dedicated test structure under:

```text
src/test/java
src/test/resources
```

There is also a specific tester configuration file:

```text
src/main/resources/task-tester.properties
```

This separation helps keep application logic, population tasks, and automated validation clearly organised.

---

## Data and UI Resources

The repository includes additional resources for:

- **Initial and sample datasets** under `WEB-INF/data`
- **View templates** under `WEB-INF/views`
- **Reusable tags and presentation resources** under `WEB-INF/tags`
- **Validation message files** in English and Spanish

This structure suggests a layered MVC-style organisation, combining business logic, persistence-related configuration, and server-rendered UI resources.

---

## Reports

The `reports/` directory stores project documentation for the different iterations of the academic assignment:

- `reports/C1`
- `reports/C2`

This makes the repository useful not only as a codebase, but also as a record of the project evolution.

---

## Full Development History

This repository contains a snapshot of the final state of the project.

> Due to repository ownership constraints, the full commit history is maintained in a separate repository.

The complete development history, including **700+ commits**, iterative improvements, and the full evolution of the project, can be found here:

**[Full Repository with Commit History](https://github.com/BVP2455/Acme-ANS-C2)**

This approach helps preserve the complete work in case the original repository becomes unavailable or access is restricted in the future.

---

## Contributors

- José Luis Cegrí Marcos (Student #1)
- Miguel Yan García Azuara (Student #2)
- Carlos Galea Magro (Student #3)
- Francisco Javier Martos Romero (Student #4)
- Francisco Gago Vázquez (Student #5)

---

## License

This project includes an academic, non-commercial license statement provided by the original Acme framework authors.

Please review [`LICENSE.txt`](./LICENSE.txt) before reusing or redistributing the code.
