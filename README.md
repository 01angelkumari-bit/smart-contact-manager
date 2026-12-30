# Smart Contact Manager

### A Personal Relationship Management System built with Java and Spring Boot

## Overview

Smart Contact Manager is a web-based application designed to help users maintain, organize and manage their personal and professional contact information from one centralized platform.

Traditional contact applications primarily focus on storing names, phone numbers and email addresses. This project explores a broader approach to contact management by providing a foundation for organizing meaningful personal and professional connections.

The long-term vision is to evolve this application into a lightweight Personal Relationship Management System (PRM), where users can not only store contact information but also categorize contacts, maintain interaction history and manage follow-up activities.

The application is being developed using Java, Spring Boot, Spring Data JPA, Spring Security, Hibernate, MySQL and Thymeleaf.

---

## Problem Statement

People interact with different types of contacts every day:

- Friends and family members.
- College classmates and professors.
- Recruiters and HR professionals.
- Colleagues and professional connections.
- Clients and business contacts.

Managing information about all these people can become difficult when details are scattered across different applications, spreadsheets and personal notes.

Existing contact applications mainly focus on contact storage and synchronization.

Smart Contact Manager aims to explore an additional layer: organizing contact information in a structured and personalized way, with future support for relationship tracking and follow-up management.

## Project Objectives

- Provide a centralized platform for managing personal and professional contacts.
- Maintain detailed information about each contact.
- Ensure users can access only their own contact data.
- Provide secure authentication and authorization.
- Support profile and contact image uploads.
- Build a scalable foundation for search, pagination, categorization and relationship management.
- Apply backend engineering concepts such as database relationships, layered architecture and secure resource access.

---

## Key Features

### 1. User Authentication and Authorization

- User registration and login.
- Secure password storage using BCrypt.
- Spring Security-based authentication.
- Role-based access control.
- Separate access for normal users and administrators.
- Protected user-specific application routes.

### 2. Contact Management

Users can perform complete CRUD operations:

- Add new contacts.
- View saved contacts.
- Update contact information.
- Delete contacts.
- Store names, nicknames, email addresses, phone numbers, work information and addresses.
- Maintain additional information through contact descriptions.

### 3. User Profile Management

- View personal profile information.
- Update name and profile description.
- Upload and update profile pictures.
- Display profile pictures in the dashboard.
- Securely access personal profile images.

### 4. Contact Image Management

- Upload contact profile pictures.
- Replace existing contact images.
- Display uploaded images.
- Delete associated images when contacts are deleted.
- Validate supported image formats and file sizes.

### 5. Account Settings

- Change registered email address.
- Change account password.
- Verify the current password before sensitive account changes.
- Password hashing using BCrypt.

### 6. Administrator Functionality

- Administrator dashboard.
- View registered users.
- Enable or disable user accounts.
- Delete users.

---

## What Makes This Project Different?

Smart Contact Manager is not intended to compete with applications such as Google Contacts in contact synchronization.

Its focus is on structured contact management and the development of relationship-management capabilities.

Consider a student preparing for placements.

They may interact with:

- Recruiters from different companies.
- Professors and mentors.
- Alumni working in different organizations.
- Internship coordinators.
- Professional connections.

Instead of maintaining scattered information, the application aims to provide one organized place to maintain these connections.

The planned relationship-management capabilities will allow users to:

- Categorize contacts.
- Add multiple tags to contacts.
- Record previous interactions.
- Schedule follow-up reminders.
- Track professional and personal connections.

This makes the project more than a traditional contact CRUD application.

---

## Technology Stack

| Technology      | Purpose                               |
| --------------- | ------------------------------------- |
| Java            | Backend programming language          |
| Spring Boot     | Application development               |
| Spring MVC      | Request handling and controller layer |
| Spring Security | Authentication and authorization      |
| Spring Data JPA | Database interaction                  |
| Hibernate       | ORM implementation                    |
| MySQL           | Relational database                   |
| Thymeleaf       | Server-side HTML rendering            |
| Bootstrap 5     | Responsive user interface             |
| Maven           | Dependency and build management       |
| BCrypt          | Password hashing                      |

---

## Application Architecture

The application follows a layered Spring Boot architecture.

```text
                 CLIENT / BROWSER
                        |
                        |
                  HTTP REQUEST
                        |
                        v
              SPRING SECURITY
                        |
                        |
                        v
                  CONTROLLER
                        |
                        |
                        v
                   REPOSITORY
                        |
                        |
                        v
                  SPRING DATA JPA
                        |
                        |
                        v
                     HIBERNATE
                        |
                        |
                        v
                     MYSQL
```

### Main Application Layers

**Controller Layer**

Responsible for handling HTTP requests, receiving user input and returning appropriate views or redirects.

**Repository Layer**

Responsible for database operations using Spring Data JPA repositories.

**Entity Layer**

Defines the application's database entities and their relationships.

**Service Layer**

Contains reusable business logic, including image storage and retrieval operations.

**Configuration Layer**

Contains application configuration such as Spring Security and authentication setup.

---

## Database Design

The current application contains two primary entities:

### User

Stores user account information.

Important attributes:

- User ID
- Name
- Email
- Password
- Role
- Account status
- Profile image
- About information

### Contact

Stores contact information belonging to a user.

Important attributes:

- Contact ID
- Name
- Nickname
- Email
- Phone number
- Work
- Address
- About
- Image URL
- User reference

### User-Contact Relationship

A user can maintain multiple contacts.

```text
USER
 |
 | One-to-Many
 |
CONTACT
```

The Contact entity contains a foreign key referencing the User entity.

This relationship ensures that contacts can be associated with their respective owners.

---

## Security Considerations

Security is an important part of the application.

Implemented security measures include:

- BCrypt password hashing.
- Authentication through Spring Security.
- Role-based authorization.
- User-specific contact access.
- Ownership checks before accessing or modifying contacts.
- Protected profile and contact image endpoints.
- Validation of uploaded image types and sizes.
- Current-password verification for sensitive account changes.

The application is designed to prevent users from accessing another user's private contact information through manipulated resource identifiers.

---

## Project Structure

```text
src/main/java/com/practice/

    config/
        MyConfig.java

    controller/
        HomeController.java
        UserController.java
        ContactController.java
        AccountController.java
        AdminController.java

    dao/
        UserRepository.java
        ContactRepository.java

    entities/
        User.java
        Contact.java

    helper/
        Message.java

    service/
        UserDetailsServiceImpl.java
        ContactImageService.java
        ProfileImageService.java
```

```text
src/main/resources/

    templates/
        normal_user/
        admin/
        base.html
        home.html
        login.html
        register.html

    static/
        css/
            style.css
```

---

## Getting Started

### Prerequisites

Install the following:

- Java JDK
- Maven
- MySQL Server
- IntelliJ IDEA or another Java IDE

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### 2. Open the Project

Open the cloned project in IntelliJ IDEA.

Allow Maven to download the required dependencies.

### 3. Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE smartcontact;
```

### 4. Configure Database Connection

Update your `application.properties` file.

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smartcontact
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8282

app.upload.dir=uploads/contacts
app.profile-upload.dir=uploads/profiles
```

Configure your database credentials using environment variables.

Do not commit database passwords or other secrets to GitHub.

### 5. Run the Application

Using IntelliJ IDEA:

Run:

```text
ContactManagerApplication.java
```

Or use Maven:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

### 6. Open the Application

```text
http://localhost:8282
```

Register a new account and start managing your contacts.

---
## Application Screenshots

### 1. About Page
![About Page](screenshots/01_about.png)

### 2. User Registration
![Signup Page](screenshots/02_signup.png)

### 3. User Login
![Login Page](screenshots/03_login.png)

### 4. User Dashboard
![User Dashboard](screenshots/04_user_dashboard.png)

### 5. Profile Management
![Profile Upload](screenshots/05_user_profile_upload.png)

### 6. Account Settings
![Account Settings](screenshots/06_acccount_Settings.png)

### 7. Add Contact
![Add Contact](screenshots/07_user_add_contact.png)

### 8. Contact Management
![Added Contact](screenshots/08_added_contact.png)

### 9. Updated User Dashboard
![Updated Dashboard](screenshots/09_updated_user_dashboard.png)

### 10. Admin Dashboard
![Admin Dashboard](screenshots/10_admin_dashboard.png)

### 11. Admin User Management
![Admin User View](screenshots/11_admin_to_user_view.png)

## Future Implementations / Roadmap

The following features are planned to evolve the application into a more complete Personal Relationship Management System.

### Contact Organization

- [ ] Contact search.
- [ ] Pagination and sorting.
- [ ] Custom contact categories.
- [ ] Multiple tags per contact.
- [ ] Filter contacts by category and tags.

### Relationship Management

- [ ] Contact interaction history.
- [ ] Record calls, meetings and conversations.
- [ ] Personal notes for each interaction.
- [ ] Follow-up reminders.
- [ ] Upcoming reminder dashboard.

### Data Management

- [ ] Duplicate contact detection.
- [ ] CSV contact import.
- [ ] CSV and Excel export.
- [ ] Contact backup and restoration.

### Security and Reliability

- [ ] Email ownership verification.
- [ ] Forgot-password functionality.
- [ ] Improved uploaded-file content validation.
- [ ] Stronger session management.
- [ ] Automated testing.

### Dashboard Improvements

- [ ] Contact statistics.
- [ ] Category-wise contact analytics.
- [ ] Recent interaction summaries.
- [ ] Upcoming follow-up overview.
---
## Engineering Concepts Explored
This project provides practical experience with:
- Layered application architecture.
- REST and MVC request handling.
- Authentication and authorization.
- Role-based access control.
- Relational database design.
- One-to-Many and Many-to-One relationships.
- Spring Data JPA.
- Hibernate ORM.
- Secure file upload and retrieval.
- Server-side rendering using Thymeleaf.
- Separation of business logic and persistence logic.

---

## Current Development Status

The application currently supports user authentication, role-based access, contact CRUD operations, user profile management, account settings and secure image management.

Search, pagination, categories and tags are the next development milestones.

This project is actively evolving, with an emphasis on learning and applying real-world backend engineering concepts.

---
## Author
Developed as a hands-on Java and Spring Boot backend engineering project.
**Project:** Smart Contact Manager
**Architecture:** Layered Spring Boot Application
**Database:** MySQL
---
## License
Copyright (c) 2026.
This project is developed for educational, learning, and professional portfolio demonstration purposes.
All rights reserved. No permission is granted to reproduce, distribute, or commercially use this project without prior permission from the author.