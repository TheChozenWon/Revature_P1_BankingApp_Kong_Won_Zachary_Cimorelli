# P1_BankingApp_Kong_Won_Zachary_Cimorelli
Revature paid training first team project

Due/presents on 12/4/2026

This README.md will explain:

1. The application purpose
2. Features (customer and employee)
3. Technologies used
4. Project architecture
5. PostgreSQL database design (with schema or ER diagram)
6. MongoDB database design (collections, sample documents, indexes)
7. Why each type of data is stored in the database it is
8. How cross-database references and consistency are handled
9. Configuration process
10. How employee accounts are created or seeded
11. Setup and run instructions (including starting both databases)
12. Test instructions
13. DAO implementation
14. Known limitations
15. Optional enhancements completed

## Java Runtime

The project targets Java 25. Use a Java 25 JDK to compile and run it, with Maven available on `PATH`:

```powershell
mvn clean test-compile
mvn clean test
```
    
There are no commits on passwords, credentials, or private database connection values to the repository.

Key notes:
1. A backend-focused project to build a console-based banking application using Java
2. After finishing the project, we test and make screenshots and take key notes of our project.
3. 5 layers to go through and check with when building our project
4. We will use maven, push/commit changes every 2 days
5. For mongoDB, it stores employee notes and activity logs.
6. Connection URLs, usernames, and passwords must come from configuration and not source code
7. We'll do command line for user interations

Kong's roles:
1. Create Application models
2. MongoDB (via the MongoDB Java Driver)
3. MongoDB DAO's and Implementations
4. Employee, ActivityLog, and AccountNotes Services
5. Console Interface
6. Validation and Exception Handling
7. Testing

Zach's roles:
1. Setup project (Maven)
2. PostgreSQL (via JDBC)
3. PostgreSQL DAO's and Implementations
4. Account, Transaction, Customer Services
5. Validation and Exception Handling
6. Testing

## Purpose
Console based banking application that provides functionality for both customers and employees. Grants customers the ability to register/login and manage their bank accounts. Allows employees
to assist customers with bank functions and perform adminstrative tasks.

## Features
* Customers
    * Register
    * Login
    * Open Accounts (Checking and Savings)
    * View Accounts
    * Make a deposit
    * Make a withdrawal
    * Perform a transfer between accounts
    * Perform a wire transfer with employee assistance
    * View Accounts
    * Close Accounts
* Employees
    * Login
    * View customers accounts
    * Freeze/unfreeze accounts
    * Leave account notes (suspicious behavior, etc...)
    * Assist customers in wire transfers

## Technologies Used
* Java
* Maven
* Database
    * PostgreSQL
    * MongoDB
    * JDBC
    * MongoDB Driver
* Other Tools
    * JUnit
    * Mockito
    * Git/GitHub

## Architecure
* This application uses two databases, PostgreSQL and MongoDB.
* Java is the main language used to construct this project.
* MongoDB Driver / JDBC used for database connections.
* Maven is used as the pacakage manager.
  
* This application follows a layered architecture that separates
user interaction, business logic, database access, and data models.

1. Presentation Layer
   - Handles console menus and user input.
   - Provides separate menus for customers and employees.

2. Service Layer
   - Handles business logic and validation.
   - Enforces role-based permissions.
   - Coordinates database operations.

3. DAO Layer
   - Provides interfaces for database operations.
   - Separates database logic from business logic.

4. Model Layer
   - Contains Java classes representing customers,
     employees, accounts, transactions, notes, and logs.

5. Database/Configuration Layer
   - Manages PostgreSQL JDBC connections.
   - Manages MongoDB connections.
   - Loads database configuration.
Note: From top to bottom, console interface to the service layer to either DAO interfaces or the model layer. The DAO interfaces points to the PostgreSQL and MongoDB DAO interfaces then to the DB servers.
A configuration would point to both databases as well.

## PostgreSQL Database Design
```sql
CREATE TABLE bank.employees (
    employee_id SERIAL PRIMARY KEY NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(200) UNIQUE NOT NULL,
    password VARCHAR(200) NOT NULL,
    job_title VARCHAR(100),
    created_at TIMESTAMP
);

CREATE TABLE bank.customers (
    customer_id SERIAL PRIMARY KEY NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(200) UNIQUE NOT NULL,
    password VARCHAR(200) NOT NULL,
    phone_number VARCHAR(20),
    address VARCHAR(200),
    created_at TIMESTAMP
);

CREATE TYPE account_type AS ENUM ('CHECKING', 'SAVING');
CREATE TYPE account_status AS ENUM ('ACTIVE', 'FROZEN', 'CLOSED');

CREATE TABLE bank.accounts (
    account_id SERIAL PRIMARY KEY NOT NULL,
    customer_id INTEGER REFERENCES bank.customers(customer_id) NOT NULL,
    account_number VARCHAR(200) UNIQUE NOT NULL,
    balance NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (balance >= 0),
    account_type account_type NOT NULL,
    account_status account_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP
);

CREATE TYPE transaction_type AS ENUM ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER', 'WIRE_TRANSFER');

CREATE TABLE bank.transactions (
    transaction_id SERIAL PRIMARY KEY NOT NULL,
    from_account_id INTEGER REFERENCES bank.accounts(account_id),
    to_account_id INTEGER REFERENCES bank.accounts(account_id),
    initiated_by_employee INTEGER REFERENCES bank.employees(employee_id), -- NULLABLE
    transaction_type transaction_type NOT NULL,
    amount NUMERIC(10,2) NOT NULL CHECK (amount > 0),
    description VARCHAR(250),
    created_at TIMESTAMP,
    CHECK (from_account_id IS NOT NULL OR to_account_id IS NOT NULL),
    CHECK (from_account_id IS NULL OR to_account_id IS NULL OR from_account_id <> to_account_id)
); 
```

## MongoDB Database Design

Our MongoDB database is named `banking_app`.

Collection 1 includes account_notes and it stores employee-created notes associated with customer bank accounts.

Fields:
- _id: MongoDB ObjectId
- accountId: PostgreSQL account ID
- employeeId: PostgreSQL employee ID
- transactionId: Optional PostgreSQL transaction ID
- noteText: Contents of the employee note
- tags: Array of note category strings
- createdAt: Timestamp

A sample document example:

{
  "_id": "ObjectId(...)",
  "accountId": 101,
  "employeeId": 5,
  "transactionId": null,
  "noteText": "Customer requested a payment extension.",
  "tags": ["payment", "follow-up"],
  "createdAt": "2026-12-04T18:30:00"
}

Collection 2 includes activity_logs and it stores records of significant employee actions.

Fields:
- _id: MongoDB ObjectId
- employeeId: PostgreSQL employee ID
- actionType: Type of employee action
- accountId: Related account ID
- customerId: Related customer ID
- details: Additional information
- timestamp: Date and time of action

A sample document example:

{
  "_id": "ObjectId(...)",
  "employeeId": 5,
  "actionType": "ACCOUNT_NOTE_CREATED",
  "accountId": 101,
  "customerId": 20,
  "details": "Employee created an account note.",
  "timestamp": "2026-12-04T18:30:00"
}

A few of our indexes:

db.account_notes.createIndex({accountId: 1})
db.account_notes.createIndex({tags: 1})
db.activity_logs.createIndex({employeeId: 1})
db.activity_logs.createIndex({accountId: 1})
db.activity_logs.createIndex({customerId: 1})
db.activity_logs.createIndex({actionType: 1})

## Note Tag Format

Account notes support multiple tags to categorize employee notes.
Tags should follow these conventions:

- Use lowercase letters.
- Use hyphens instead of spaces.
- Avoid duplicate tags.
- Store tags as an array of strings.
- Use descriptive categories that can be reused.

Examples:
- payment
- follow-up
- suspicious-activity
- customer-contact
- fraud
- account-maintenance

The application offers suggested categories to help employees categorize notes consistently.

## Why use two databases?
Two databases are used because the types of data stored in each differ in the structure they require. 

SQL requires strictly structured tables which makes it perfect for data that requires strict rules such as our bank accounts, transactions and users (customers, and employees). Strucuture is important to these types of data because they are very sensitive, dealing with other peoples money requires the precision provided by SQL databases.

MongoDB provides a looser structure which is why we use it for account notes and activity logs. These tasks require less precision and structure as they are mostly employee facing, and it providea flexibility for something that may not fit a predetermined structure or outcome.

## How are cross database references and consistency handled?
While MongoDB is not as structured as SQL, you can still provide rules in your service layer to enforce a certain functionality. These databases frequently cross where two fields are required, account_id, and employee_id. Service layer rules are used to enforce the requirement of these two fields to ensure the data bases have them in common. This consistency allows for easy cross references between the two databases and assuring that their communication is seamless.

## Configuration
Configuration is done through and "application.properties" file which holds required and secret fields for our database connections. Our file looks like [this example.](src\main\resources\application.properties.example)

Those fields are passed as properties into the fields where they are required for application functionality.

## Employee Account Creation
- Employee accounts are created by inserting employee records into the PostgreSQL employees table.
- Employee credentials are securely hashed before storage.

## Setup Instructions

Resources needed: 
- Java JDK (version specified by the project)
- Maven
- PostgreSQL
- MongoDB
- Git
  
* PostgreSQL
    * Run the PostgreSQL script provided above in pgAdmin or similar application.
    * [Follow application.properties.example](src\main\resources\application.properties.example) to supply your databases URL, UserName, and Password.
* MongoDB
    * Start your MongoDB service or configure your MongoDB Atlas connection.
    * Ensure the banking_app database is accessible.
* Maven Project
    * Ensure JavaJDK 25 is installed
    * Ensure Maven is installed
    * Running the following installs all dependencies
```powershell
mvn clean test-compile
mvn clean test
```
## Test Instructions
Run the automated test suite:

mvn clean test
Compile test classes:
mvn clean test-compile

## DAO Implementation
* Each {daoName}DAO.java represents the interface class for each DAO.
* {daoName}DAOImpl.java represents the implementation of each DAO interface class.
* Each implementation uses its data base connection to perform functions on the database it refers to.

## Known Limitations
The AccountNotesServiceTest.Java and ActivityLogServiceTest.Java are in the service package. 
In future, it is best to put the two under the test folder where it is located at test.services instead, to follow good coding format

## Optional Enhancements
MongoDB tag searching with $in and $all.
Retrieval of distinct note tags.


Project Requirements Checklist: (When each requirement is met, do (check) to know that part is done.)
1. Project is built as a Java application using Maven or Gradle and follows a clean, organized package structure with appropriate separation of concerns. (check) 
2. Application implements appropriate object-oriented design using well-defined model classes and follows the layered architecture (Presentation, Service, Data Access, Model, and Configuration). (check)
3. Application uses PostgreSQL (via JDBC) for customers, employees, accounts, and transactions, and MongoDB (via the MongoDB Java Driver) for employee account notes and activity logs, with each accessed only through DAO interfaces. (check)
4. Application supports two roles (customer and employee) and enforces role-based access to features and data. (check)
5. Employee features include customer/account lookup, wire transfers with a required note, freezing/unfreezing accounts, creating and filtering account notes, flagging suspicious activity, and viewing activity logs. (check)
6. Significant employee actions are automatically recorded in MongoDB activity logs. (check)
7. Operations spanning both databases follow a defined, documented consistency strategy in which PostgreSQL remains the system of record. (check)
8. Application implements all user stories while enforcing appropriate business rules, validation, and exception handling. (check)
9. Application uses secure and appropriate database practices, including prepared statements and JDBC transactions (PostgreSQL), appropriate indexes (MongoDB), proper resource management, securely hashed credentials, and externalized configuration values. (check)
10. Console interface provides a clear, intuitive user experience with role-appropriate menus, navigation, input validation, and user-friendly error messages. (check)
11. Application demonstrates clean, maintainable, and well-documented code that follows established Java coding standards and best practices. (check)
12. Application includes a comprehensive suite of automated tests covering the application's business logic, role permissions, note/logging rules, and critical functionality, runnable without live databases. (check)
13. Project includes a complete README with setup instructions, architecture overview, both database designs, configuration, and execution steps. (check)
14. Project is maintained in a Git repository with meaningful commit history demonstrating consistent development throughout the project. (check)
