# Personal Finance Manager

A modern desktop personal finance management application built with Java Swing and SQLite.

## Features

- **Dashboard**: Overview of finances with total balance, monthly income/expenses, net savings, budget utilization, and recent transactions.
- **Accounts**: Manage checking, savings, and other account types with balances.
- **Transactions**: Track all income and expense transactions with categories and accounts.
- **Categories**: Organize transactions with custom categories and colors.
- **Budgets**: Set monthly budget limits per category and track spending against them.
- **Savings Goals**: Set financial goals and track progress towards them.
- **Recurring Payments**: Automate recurring transactions (daily, weekly, monthly, quarterly).
- **Reports & Analytics**: Generate monthly reports, view analytics, export/import CSV, convert currencies, and generate PDF reports.

## Tech Stack

- **Frontend**: Java 17 + Swing
- **Database**: SQLite
- **Build**: Maven
- **Utilities**: OpenCSV (CSV), iText 8 (PDF)

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+

### Run the application

```bash
./run.sh
```

Or manually:

```bash
mvn clean package -DskipTests
java -jar target/personal-finance-manager-1.0.0.jar
```

## Screenshots

### Dashboard
![Dashboard](screenshots/Screenshot_20260812_084831.png)

### Accounts
![Accounts](screenshots/Screenshot_20260812_084946.png)

### Transactions
![Transactions](screenshots/Screenshot_20260812_085007.png)

### Categories
![Categories](screenshots/Screenshot_20260812_085132.png)

### Reports & Analytics
![Reports](screenshots/Screenshot_20260812_085202.png)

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
