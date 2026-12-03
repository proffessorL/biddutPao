# Project Structure Guide

This guide explains what each folder in the `biddutpao` project does and how the parts work together.
The application is a Spring Boot app organized into clear layers: web → service → repository → database.
Each package has a single responsibility, which makes the code easier to read and change.

## Overall flow

```
Browser / JavaScript
        |
        v
web (controllers)  ->  service (business logic)  ->  repository (data access)  ->  database
```

## BiddutpaoApplication.java (root)

This is the entry point of the Spring Boot application and contains the `main` method. Running it starts the embedded web server and boots the whole application. It also carries `@SpringBootApplication`, which tells Spring to scan this package and everything under it. It contains no business logic and is only responsible for starting the app.

## config

The `config` folder holds application setup code that runs at startup, separate from business logic. In this project it contains `DataInitializer`, which seeds the database with demo users, wallets, listings, and trades. Config classes are used to prepare the application environment rather than to serve user requests. Think of it as the preparation done before the app starts working.

## domain/entity

The `entity` folder contains the JPA entity classes that map directly to database tables. Each class (such as `Trade`, `Wallet`, or `Prosumer`) becomes a table, and each field becomes a column. These are the core data objects that the service and repository layers read and write. Entities should hold data and simple behavior, not complex business rules.

## domain/enums

The `enums` folder contains enums, which are fixed lists of allowed values. Examples are `TradeStatus` (`PENDING`, `COMPLETED`, etc.) and `UserRole` (`PROSUMER`, `CONSUMER`, `ADMIN`). Using enums guarantees a field can only hold a valid, predefined value and prevents typos. They keep status and role values consistent across the whole codebase.

## dto

The `dto` folder contains Data Transfer Objects, which are simple carriers of data between the outside world and the application. Request DTOs (like `RegisterRequest`) bring data in from forms, while response DTOs (like `TradeReceiptDto`) send data back out. They are not stored in the database and keep the API separate from the database entities. This lets the app control exactly which fields go in and out.

## exception

The `exception` folder contains the error-handling code. It has custom exceptions such as `InsufficientBalanceException` and `ListingUnavailableException` that describe specific problems clearly. It also has `GlobalExceptionHandler`, which catches those errors in one central place and converts them into proper HTTP responses. This keeps error handling consistent and stops raw errors from leaking to users.

## repository

The `repository` folder contains the interfaces that talk to the database. Spring Data JPA automatically generates the queries from method names, so you rarely write SQL by hand. For example, `TradeRepository` can find trades by status or trade code just from the method name. Repositories only handle data access and contain no business logic.

## security

The `security` folder contains the code that decides who can log in and what they are allowed to do. `SecurityConfig` defines which pages are public and which require a role, while `AppUserDetailsService` loads users from the database. Handlers like `AuthFailureHandler` and `RoleBasedSuccessHandler` control what happens after a successful or failed login. `CsrfCookieFilter` adds protection against forged form submissions.

## service

The `service` folder contains the business logic, which is the "brain" of the application. Services such as `TradeService` and `WalletService` apply the rules, check balances, and coordinate between repositories. Controllers call services, and services call repositories, keeping the layers cleanly separated. This is where decisions are made, not just where data is fetched or displayed.

## web/controller

The `web/controller` folder contains the page controllers that serve HTML pages using Thymeleaf. `PageController` renders screens like the dashboard and marketplace, while `LoginController` and `RegistrationController` handle login and sign-up. They receive browser requests, call the services they need, and return a view name or redirect. They contain as little logic as possible and delegate the real work to the service layer.

## web/controller/api

The `web/controller/api` folder contains REST controllers that return JSON instead of HTML. These endpoints are used by the JavaScript in the browser to load and update data without a full page reload. Examples include `TradeApiController`, `WalletApiController`, and `MarketplaceApiController`. They behave like the page controllers but produce data responses for AJAX calls.

## web/view

The `web/view` folder contains small view-model classes used only for rendering pages. In this project it holds `ScreenTab`, which describes the navigation tabs shown in the UI. These classes are not persisted and are not part of the API. They exist purely to make the templates easier to render.

## resources

The `resources` folder holds all non-Java files. `templates/` contains the Thymeleaf HTML pages, `static/` contains CSS, JavaScript, and images, and `db/migration/` contains the Flyway SQL scripts that build the database schema. `application.properties` and its profile variants configure the app for different environments. Together these supply everything the Java code needs at runtime.
