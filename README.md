# Personal Finance Manager

A comprehensive personal finance management application built with Spring Boot and PostgreSQL.

## Features

- **Dashboard**: Overview of finances with total balance, monthly income/expenses, net savings, budget utilization, and recent transactions.
- **Income & Expenses Management**: Track all income and expense transactions with categories and accounts.
- **Categories**: Organize transactions with custom categories and colors.
- **Budgets**: Set monthly budget limits per category and track spending against them.
- **Savings Goals**: Set financial goals and track progress towards them.
- **Recurring Payments**: Automate recurring transactions (daily, weekly, monthly, quarterly).
- **Monthly Reports**: Generate detailed monthly financial reports.
- **Financial Analytics**: Get insights including average monthly spending, highest/lowest expenses, savings rate, and top spending categories.
- **Multiple Accounts**: Support for checking, savings, and other account types.
- **CSV Import/Export**: Export transactions to CSV and import from CSV files.
- **PDF Reports**: Generate monthly financial reports as PDF documents.
- **Currency Conversion**: Convert amounts between supported currencies.
- **Database Backup**: Backup the database with a single API call.

## Tech Stack

- **Backend**: Java 17 + Spring Boot 3.4.7
- **Database**: PostgreSQL 16
- **Build**: Maven
- **Utilities**: OpenCSV (CSV), iText 8 (PDF)

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 16+

### Local Setup

1. Create PostgreSQL database:
   ```bash
   createdb personal_finance
   ```

2. Run the application:
   ```bash
   mvn clean install
   java -jar target/personal-finance-manager-1.0.0.jar
   ```

3. The API will be available at `http://localhost:8080`

### Docker Setup

```bash
docker-compose up --build
```

The API will be available at `http://localhost:8080` and PostgreSQL at `localhost:5432`.

## API Endpoints

### Dashboard
- `GET /api/dashboard` - Get dashboard data

### Accounts
- `GET /api/accounts` - Get all accounts
- `POST /api/accounts` - Create account
- `GET /api/accounts/balance` - Get total balance

### Transactions
- `GET /api/transactions` - Get all transactions
- `POST /api/transactions` - Create transaction
- `PUT /api/transactions/{id}` - Update transaction
- `DELETE /api/transactions/{id}` - Delete transaction

### Categories
- `GET /api/categories` - Get all categories
- `POST /api/categories` - Create category
- `PUT /api/categories/{id}` - Update category
- `DELETE /api/categories/{id}` - Delete category

### Budgets
- `GET /api/budgets` - Get all budgets
- `POST /api/budgets` - Create budget
- `PUT /api/budgets/{id}` - Update budget
- `DELETE /api/budgets/{id}` - Delete budget

### Savings Goals
- `GET /api/savings-goals` - Get all goals
- `POST /api/savings-goals` - Create goal
- `PUT /api/savings-goals/{id}` - Update goal
- `DELETE /api/savings-goals/{id}` - Delete goal

### Recurring Payments
- `GET /api/recurring-payments` - Get all payments
- `POST /api/recurring-payments` - Create payment

### Reports & Analytics
- `GET /api/dashboard/report?year=2024&month=8` - Get monthly report
- `GET /api/analytics?startDate=2024-01-01&endDate=2024-12-31` - Get analytics

### Export/Import
- `POST /api/export-import/csv/export` - Export transactions to CSV
- `POST /api/export-import/csv/import` - Import transactions from CSV
- `POST /api/export-import/pdf/report` - Generate PDF report
- `GET /api/export-import/currency/convert?amount=100&from=USD&to=EUR` - Convert currency
- `POST /api/export-import/backup?databaseName=personal_finance&backupPath=/backup` - Backup database

## Database Schema

The application uses the following tables:
- `users` - User accounts
- `accounts` - Bank accounts (checking, savings, etc.)
- `categories` - Transaction categories
- `transactions` - Income and expense transactions
- `budgets` - Budget definitions per category
- `savings_goals` - Financial savings goals
- `recurring_payments` - Recurring payment schedules

All schemas are defined in `src/main/resources/db/migration/schema.sql`.

## License

MIT
