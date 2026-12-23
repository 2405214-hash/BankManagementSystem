# MyBank – Bank Management System

A simple web-based Bank Management System built using **Java, Spring Boot, SQLite, HTML, CSS, and JavaScript**.

MyBank allows users to create bank accounts, deposit and withdraw money, check account balances, and view transaction history through a responsive web interface.

## Features

- **Create Account:** Create a new bank account with an account holder's name.
- **Check Account:** Retrieve account details using an account number.
- **Deposit Money:** Add money to an existing account.
- **Withdraw Money:** Withdraw money while checking available balance.
- **Transaction History:** View deposit and withdrawal records.
- **Input Validation:** Handles invalid inputs and insufficient balance.
- **Responsive Interface:** Designed for desktop, tablet, and mobile screens.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 25 | Backend programming |
| Spring Boot | REST API development |
| SQLite | Database management |
| JDBC | Database connectivity |
| HTML | Webpage structure |
| CSS | Styling and responsive design |
| JavaScript | Frontend functionality |
| Maven | Project and dependency management |

## Project Structure

```text
BankManagementSystem/
├── src/
│   ├── main/
│   │   ├── java/com/bank/
│   │   │   ├── BankAccount.java
│   │   │   ├── BankManagementApplication.java
│   │   │   ├── BankService.java
│   │   │   ├── DatabaseConnection.java
│   │   │   ├── Main.java
│   │   │   └── controller/
│   │   │       ├── AccountController.java
│   │   │       ├── HomeController.java
│   │   │       └── TransactionController.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html
│   │           ├── css/style.css
│   │           └── js/script.js
│   └── test/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## How to Run the Project

### Prerequisites
- Java JDK 25
- Git (optional)

### Steps

1. Clone the repository:

```bash
git clone https://github.com/2405214-hash/BankManagementSystem
```

2. Navigate to the project directory:

```bash
cd BankManagementSystem
```

3. Run the Spring Boot application using Maven Wrapper:

```bash
.\mvnw.cmd spring-boot:run
```

4. Open your browser and visit:

```text
http://localhost:8086/
```

The SQLite database is initialized automatically when the application starts.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/status` | Check backend status |
| POST | `/api/accounts?name={name}` | Create an account |
| GET | `/api/accounts/{accountNumber}` | Retrieve account details |
| POST | `/api/transactions/deposit` | Deposit money |
| POST | `/api/transactions/withdraw` | Withdraw money |
| GET | `/api/transactions/{accountNumber}` | Retrieve transaction history |

## Database

The project uses SQLite to store:
- Account information
- Account balances
- Transaction records

The database file (`bank.db`) is generated locally when the application initializes.

## Future Improvements

- User authentication and authorization
- Enhanced transaction reporting
- Improved account management features

## Author

**Pallavi Dash**

Computer Science Undergraduate

---

*MyBank – Simple and secure banking management.*
