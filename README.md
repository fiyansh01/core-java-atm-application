#  Pokemon Bank ATM - Terminal Simulation System

A robust, console-based ATM Banking Simulator built using **Core Java**. This project demonstrates industry-standard object-oriented programming (OOP) practices, clean architectural layering (MVC), and professional custom exception handling to ensure secure and runtime-safe banking operations.

---

##  Key Features

- **Secure Authentication:** Validates user card numbers and 4-digit PINs against an in-memory database.
- **Transactional Logic:** Supports real-time balance inquiries, deposits, and cash withdrawals.
- **Business Rule Enforcement:** Automatically blocks transactions that breach the mandatory minimum balance requirement ($₹1000$).
- **Session Control:** Complete login/logout session flow equipped with a direct `System.exit(0)` terminal shutdown mechanism.

---

##  Tech Stack & Architecture

- **Language:** Java (JDK 8 or higher)
- **Concepts Used:** Object-Oriented Programming (Encapsulation, Data Hiding), Java Collections Framework (`ArrayList`), State Management.
- **Design Pattern:** Decoupled architecture separating the **Model** (`Account`), **Controller/Service** (`BankService`), and **View** (`ATMTerminal`).

---

##  Custom Exception Handling Framework

Instead of relying on basic conditional prints, this project leverages a production-grade custom exception hierarchy to handle edge cases gracefully without runtime crashes:

1. `InvalidPinException`: Thrown immediately when a user enters an incorrect 4-digit PIN, triggering a graceful loop continuation for re-entry.
2. `InsufficientFundsException`: Triggered when a withdrawal request violates the `MIN_BALANCE` constant restriction.

---

##  Project Structure

```text
ATMSimulation/
│
├── Account.java                      # Model Layer (Encapsulated Data & Rules)
├── BankService.java                  # Controller Layer (Business Logic & Session)
├── ATMTerminal.java                  # View Layer (User Interactive Dashboard)
├── InvalidPinException.java          # Custom Exception for Auth Failures
├── InsufficientFundsException.java   # Custom Exception for Balance Violations
└── README.md                         # Project Documentation
