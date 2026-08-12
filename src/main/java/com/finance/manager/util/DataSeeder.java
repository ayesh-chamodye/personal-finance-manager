package com.finance.manager.util;

import com.finance.manager.model.*;
import com.finance.manager.service.*;
import com.finance.manager.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DataSeeder {

    public static void seed() {
        CategoryRepository categoryRepo = new CategoryRepository();
        AccountRepository accountRepo = new AccountRepository();
        TransactionRepository transactionRepo = new TransactionRepository();
        BudgetRepository budgetRepo = new BudgetRepository();
        SavingsGoalRepository savingsRepo = new SavingsGoalRepository();
        RecurringPaymentRepository recurringRepo = new RecurringPaymentRepository();

        CategoryService categoryService = new CategoryService();
        AccountService accountService = new AccountService();
        TransactionService transactionService = new TransactionService();
        BudgetService budgetService = new BudgetService();
        SavingsGoalService savingsGoalService = new SavingsGoalService();
        RecurringPaymentService recurringService = new RecurringPaymentService();

        boolean hasData = categoryRepo.findAll().size() > 0;
        boolean hasAugust = transactionRepo.findAll().stream()
                .anyMatch(t -> t.getDate() != null && t.getDate().getMonthValue() == 8 && t.getDate().getYear() == 2026);

        if (!hasData) {
            seedBaseData(categoryService, accountService, transactionService, budgetService, savingsGoalService, recurringService);
        }

        if (!hasAugust) {
            seedAugustData(transactionService, accountService, categoryService, budgetService);
        }
    }

    private static void seedBaseData(CategoryService categoryService, AccountService accountService,
                                     TransactionService transactionService, BudgetService budgetService,
                                     SavingsGoalService savingsGoalService, RecurringPaymentService recurringService) {
        Category salary = createCategory(categoryService, "Salary", "INCOME", "Monthly salary", "#4CAF50");
        Category freelance = createCategory(categoryService, "Freelance", "INCOME", "Freelance income", "#8BC34A");
        Category groceries = createCategory(categoryService, "Groceries", "EXPENSE", "Food and groceries", "#FF9800");
        Category rent = createCategory(categoryService, "Rent", "EXPENSE", "Monthly rent", "#F44336");
        Category transport = createCategory(categoryService, "Transport", "EXPENSE", "Bus, fuel, taxi", "#2196F3");
        Category utilities = createCategory(categoryService, "Utilities", "EXPENSE", "Electricity, water, internet", "#9C27B0");
        Category dining = createCategory(categoryService, "Dining Out", "EXPENSE", "Restaurants and cafes", "#E91E63");
        Category entertainment = createCategory(categoryService, "Entertainment", "EXPENSE", "Movies, games, subscriptions", "#00BCD4");
        Category health = createCategory(categoryService, "Health", "EXPENSE", "Medical expenses", "#009688");
        Category shopping = createCategory(categoryService, "Shopping", "EXPENSE", "Clothes, gadgets", "#FF5722");

        Account checking = createAccount(accountService, "Main Checking", "CHECKING", "USD", new BigDecimal("5420.50"));
        Account savings = createAccount(accountService, "Savings Account", "SAVINGS", "USD", new BigDecimal("12000.00"));
        Account cash = createAccount(accountService, "Cash Wallet", "CASH", "USD", new BigDecimal("350.75"));

        LocalDate today = LocalDate.now();
        LocalDate start = today.minusMonths(3);

        transactionService.createTransaction(createTransaction("Monthly Salary", new BigDecimal("5000.00"), "INCOME", start.withDayOfMonth(5), "Salary deposit", checking, salary));
        transactionService.createTransaction(createTransaction("Freelance Project", new BigDecimal("1200.00"), "INCOME", start.plusMonths(1).withDayOfMonth(15), "Web design project", checking, freelance));
        transactionService.createTransaction(createTransaction("Apartment Rent", new BigDecimal("1800.00"), "EXPENSE", start.withDayOfMonth(1), "Monthly rent", checking, rent));
        transactionService.createTransaction(createTransaction("Grocery Store", new BigDecimal("245.30"), "EXPENSE", start.withDayOfMonth(3), "Weekly groceries", checking, groceries));
        transactionService.createTransaction(createTransaction("Electricity Bill", new BigDecimal("120.00"), "EXPENSE", start.withDayOfMonth(10), "Monthly electricity", checking, utilities));
        transactionService.createTransaction(createTransaction("Internet Bill", new BigDecimal("60.00"), "EXPENSE", start.withDayOfMonth(10), "Fiber internet", checking, utilities));
        transactionService.createTransaction(createTransaction("Gas Station", new BigDecimal("55.00"), "EXPENSE", start.plusWeeks(1).withDayOfMonth(7), "Fuel", checking, transport));
        transactionService.createTransaction(createTransaction("Restaurant Dinner", new BigDecimal("68.50"), "EXPENSE", start.plusWeeks(2).withDayOfMonth(14), "Italian restaurant", checking, dining));
        transactionService.createTransaction(createTransaction("Movie Tickets", new BigDecimal("32.00"), "EXPENSE", start.plusWeeks(1).withDayOfMonth(21), "Cinema", cash, entertainment));
        transactionService.createTransaction(createTransaction("Pharmacy", new BigDecimal("45.00"), "EXPENSE", start.plusMonths(1).withDayOfMonth(5), "Medicine", checking, health));
        transactionService.createTransaction(createTransaction("New Headphones", new BigDecimal("199.00"), "EXPENSE", start.plusMonths(1).withDayOfMonth(20), "Shopping", checking, shopping));
        transactionService.createTransaction(createTransaction("Salary", new BigDecimal("5000.00"), "INCOME", start.plusMonths(1).withDayOfMonth(5), "Salary", checking, salary));
        transactionService.createTransaction(createTransaction("Freelance Payment", new BigDecimal("800.00"), "INCOME", start.plusMonths(1).withDayOfMonth(18), "Logo design", checking, freelance));
        transactionService.createTransaction(createTransaction("Rent", new BigDecimal("1800.00"), "EXPENSE", start.plusMonths(1).withDayOfMonth(1), "Rent", checking, rent));
        transactionService.createTransaction(createTransaction("Groceries", new BigDecimal("189.90"), "EXPENSE", start.plusMonths(1).withDayOfMonth(3), "Groceries", checking, groceries));
        transactionService.createTransaction(createTransaction("Streaming Subscription", new BigDecimal("15.99"), "EXPENSE", start.plusMonths(1).withDayOfMonth(12), "Netflix", checking, entertainment));
        transactionService.createTransaction(createTransaction("Uber Ride", new BigDecimal("24.50"), "EXPENSE", start.plusMonths(1).withDayOfMonth(15), "Transport", cash, transport));
        transactionService.createTransaction(createTransaction("Coffee Shop", new BigDecimal("12.00"), "EXPENSE", start.plusMonths(1).withDayOfMonth(22), "Coffee", cash, dining));
        transactionService.createTransaction(createTransaction("Salary", new BigDecimal("5000.00"), "INCOME", start.plusMonths(2).withDayOfMonth(5), "Salary", checking, salary));
        transactionService.createTransaction(createTransaction("Rent", new BigDecimal("1800.00"), "EXPENSE", start.plusMonths(2).withDayOfMonth(1), "Rent", checking, rent));
        transactionService.createTransaction(createTransaction("Groceries", new BigDecimal("210.40"), "EXPENSE", start.plusMonths(2).withDayOfMonth(4), "Groceries", checking, groceries));
        transactionService.createTransaction(createTransaction("Gym Membership", new BigDecimal("49.99"), "EXPENSE", start.plusMonths(2).withDayOfMonth(10), "Health", checking, health));
        transactionService.createTransaction(createTransaction("Online Shopping", new BigDecimal("134.00"), "EXPENSE", start.plusMonths(2).withDayOfMonth(25), "Clothes", checking, shopping));

        Budget budget1 = new Budget();
        budget1.setName("Monthly Groceries");
        budget1.setCategory(groceries);
        budget1.setAmount(new BigDecimal("300.00"));
        budget1.setStartDate(start.withDayOfMonth(1));
        budget1.setEndDate(start.withDayOfMonth(30));
        budget1.setPeriod("MONTHLY");
        budget1.setSpent(new BigDecimal("0.00"));
        budget1.setDescription("Food budget");
        budget1.setStatus("ACTIVE");
        budget1.setCreatedAt(LocalDateTime.now());
        budget1.setUpdatedAt(LocalDateTime.now());
        budgetService.createBudget(budget1);

        Budget budget2 = new Budget();
        budget2.setName("Entertainment");
        budget2.setCategory(entertainment);
        budget2.setAmount(new BigDecimal("100.00"));
        budget2.setStartDate(start.withDayOfMonth(1));
        budget2.setEndDate(start.withDayOfMonth(30));
        budget2.setPeriod("MONTHLY");
        budget2.setSpent(new BigDecimal("0.00"));
        budget2.setDescription("Fun budget");
        budget2.setStatus("ACTIVE");
        budget2.setCreatedAt(LocalDateTime.now());
        budget2.setUpdatedAt(LocalDateTime.now());
        budgetService.createBudget(budget2);

        Budget budget3 = new Budget();
        budget3.setName("Transportation");
        budget3.setCategory(transport);
        budget3.setAmount(new BigDecimal("150.00"));
        budget3.setStartDate(start.withDayOfMonth(1));
        budget3.setEndDate(start.withDayOfMonth(30));
        budget3.setPeriod("MONTHLY");
        budget3.setSpent(new BigDecimal("0.00"));
        budget3.setDescription("Transport budget");
        budget3.setStatus("ACTIVE");
        budget3.setCreatedAt(LocalDateTime.now());
        budget3.setUpdatedAt(LocalDateTime.now());
        budgetService.createBudget(budget3);

        SavingsGoal goal1 = new SavingsGoal();
        goal1.setName("Vacation Trip");
        goal1.setDescription("Trip to Bali");
        goal1.setTargetAmount(new BigDecimal("3000.00"));
        goal1.setCurrentAmount(new BigDecimal("800.00"));
        goal1.setTargetDate(start.plusMonths(4));
        goal1.setStatus("ACTIVE");
        goal1.setCreatedAt(LocalDateTime.now());
        goal1.setUpdatedAt(LocalDateTime.now());
        savingsGoalService.createGoal(goal1);

        SavingsGoal goal2 = new SavingsGoal();
        goal2.setName("Emergency Fund");
        goal2.setDescription("6 months expenses");
        goal2.setTargetAmount(new BigDecimal("10000.00"));
        goal2.setCurrentAmount(new BigDecimal("4500.00"));
        goal2.setTargetDate(start.plusMonths(8));
        goal2.setStatus("ACTIVE");
        goal2.setCreatedAt(LocalDateTime.now());
        goal2.setUpdatedAt(LocalDateTime.now());
        savingsGoalService.createGoal(goal2);

        SavingsGoal goal3 = new SavingsGoal();
        goal3.setName("New Laptop");
        goal3.setDescription("MacBook Pro");
        goal3.setTargetAmount(new BigDecimal("2000.00"));
        goal3.setCurrentAmount(new BigDecimal("600.00"));
        goal3.setTargetDate(start.plusMonths(3));
        goal3.setStatus("ACTIVE");
        goal3.setCreatedAt(LocalDateTime.now());
        goal3.setUpdatedAt(LocalDateTime.now());
        savingsGoalService.createGoal(goal3);

        RecurringPayment payment1 = new RecurringPayment();
        payment1.setName("Netflix Subscription");
        payment1.setDescription("Monthly streaming");
        payment1.setAmount(new BigDecimal("15.99"));
        payment1.setFrequency("MONTHLY");
        payment1.setStartDate(start.withDayOfMonth(12));
        payment1.setEndDate(null);
        payment1.setNextDueDate(start.plusMonths(6).withDayOfMonth(12));
        payment1.setType("EXPENSE");
        payment1.setStatus("ACTIVE");
        payment1.setCategory(entertainment);
        payment1.setCreatedAt(LocalDateTime.now());
        payment1.setUpdatedAt(LocalDateTime.now());
        recurringService.createPayment(payment1);

        RecurringPayment payment2 = new RecurringPayment();
        payment2.setName("Rent Payment");
        payment2.setDescription("Monthly apartment rent");
        payment2.setAmount(new BigDecimal("1800.00"));
        payment2.setFrequency("MONTHLY");
        payment2.setStartDate(start.withDayOfMonth(1));
        payment2.setEndDate(null);
        payment2.setNextDueDate(start.plusMonths(12).withDayOfMonth(1));
        payment2.setType("EXPENSE");
        payment2.setStatus("ACTIVE");
        payment2.setCategory(rent);
        payment2.setCreatedAt(LocalDateTime.now());
        payment2.setUpdatedAt(LocalDateTime.now());
        recurringService.createPayment(payment2);

        RecurringPayment payment3 = new RecurringPayment();
        payment3.setName("Gym Membership");
        payment3.setDescription("Monthly gym fee");
        payment3.setAmount(new BigDecimal("49.99"));
        payment3.setFrequency("MONTHLY");
        payment3.setStartDate(start.withDayOfMonth(10));
        payment3.setEndDate(null);
        payment3.setNextDueDate(start.plusMonths(6).withDayOfMonth(10));
        payment3.setType("EXPENSE");
        payment3.setStatus("ACTIVE");
        payment3.setCategory(health);
        payment3.setCreatedAt(LocalDateTime.now());
        payment3.setUpdatedAt(LocalDateTime.now());
        recurringService.createPayment(payment3);
    }

    private static void seedAugustData(TransactionService transactionService, AccountService accountService,
                                       CategoryService categoryService, BudgetService budgetService) {
        Category salary = categoryService.getAllCategories().stream()
                .filter(c -> "Salary".equals(c.getName())).findFirst().orElse(null);
        Category rent = categoryService.getAllCategories().stream()
                .filter(c -> "Rent".equals(c.getName())).findFirst().orElse(null);
        Category groceries = categoryService.getAllCategories().stream()
                .filter(c -> "Groceries".equals(c.getName())).findFirst().orElse(null);
        Category utilities = categoryService.getAllCategories().stream()
                .filter(c -> "Utilities".equals(c.getName())).findFirst().orElse(null);
        Category transport = categoryService.getAllCategories().stream()
                .filter(c -> "Transport".equals(c.getName())).findFirst().orElse(null);
        Category dining = categoryService.getAllCategories().stream()
                .filter(c -> "Dining Out".equals(c.getName())).findFirst().orElse(null);
        Category entertainment = categoryService.getAllCategories().stream()
                .filter(c -> "Entertainment".equals(c.getName())).findFirst().orElse(null);
        Category health = categoryService.getAllCategories().stream()
                .filter(c -> "Health".equals(c.getName())).findFirst().orElse(null);
        Category shopping = categoryService.getAllCategories().stream()
                .filter(c -> "Shopping".equals(c.getName())).findFirst().orElse(null);
        Category freelance = categoryService.getAllCategories().stream()
                .filter(c -> "Freelance".equals(c.getName())).findFirst().orElse(null);

        Account checking = accountService.getAllAccounts().stream()
                .filter(a -> "Main Checking".equals(a.getName())).findFirst().orElse(null);
        Account cash = accountService.getAllAccounts().stream()
                .filter(a -> "Cash Wallet".equals(a.getName())).findFirst().orElse(null);

        if (salary == null || rent == null || checking == null) return;

        LocalDate aug = LocalDate.of(2026, 8, 1);

        transactionService.createTransaction(createTransaction("August Salary", new BigDecimal("5000.00"), "INCOME", aug.withDayOfMonth(5), "August salary", checking, salary));
        transactionService.createTransaction(createTransaction("August Rent", new BigDecimal("1800.00"), "EXPENSE", aug.withDayOfMonth(1), "August rent", checking, rent));
        transactionService.createTransaction(createTransaction("August Groceries", new BigDecimal("210.40"), "EXPENSE", aug.withDayOfMonth(4), "August groceries", checking, groceries));
        transactionService.createTransaction(createTransaction("Internet Bill", new BigDecimal("60.00"), "EXPENSE", aug.withDayOfMonth(10), "August internet", checking, utilities));
        transactionService.createTransaction(createTransaction("Electricity Bill", new BigDecimal("120.00"), "EXPENSE", aug.withDayOfMonth(12), "August electricity", checking, utilities));
        transactionService.createTransaction(createTransaction("Weekend Trip", new BigDecimal("180.00"), "EXPENSE", aug.withDayOfMonth(8), "Beach trip", checking, transport));
        transactionService.createTransaction(createTransaction("Restaurant", new BigDecimal("75.00"), "EXPENSE", aug.withDayOfMonth(9), "Dinner", checking, dining));
        transactionService.createTransaction(createTransaction("Concert Tickets", new BigDecimal("120.00"), "EXPENSE", aug.withDayOfMonth(15), "Music concert", checking, entertainment));
        transactionService.createTransaction(createTransaction("Pharmacy", new BigDecimal("35.00"), "EXPENSE", aug.withDayOfMonth(3), "Medicine", checking, health));
        transactionService.createTransaction(createTransaction("New Shoes", new BigDecimal("89.00"), "EXPENSE", aug.withDayOfMonth(7), "Shopping", checking, shopping));
        transactionService.createTransaction(createTransaction("Freelance Payment", new BigDecimal("950.00"), "INCOME", aug.withDayOfMonth(18), "Logo design", checking, freelance));
        transactionService.createTransaction(createTransaction("Coffee Shop", new BigDecimal("15.00"), "EXPENSE", aug.withDayOfMonth(20), "Coffee", cash, dining));
        transactionService.createTransaction(createTransaction("Gas Station", new BigDecimal("60.00"), "EXPENSE", aug.withDayOfMonth(6), "Fuel", checking, transport));

        if (groceries != null) {
            Budget augBudget1 = new Budget();
            augBudget1.setName("August Groceries");
            augBudget1.setCategory(groceries);
            augBudget1.setAmount(new BigDecimal("300.00"));
            augBudget1.setStartDate(aug.withDayOfMonth(1));
            augBudget1.setEndDate(aug.withDayOfMonth(30));
            augBudget1.setPeriod("MONTHLY");
            augBudget1.setSpent(new BigDecimal("0.00"));
            augBudget1.setDescription("August food budget");
            augBudget1.setStatus("ACTIVE");
            augBudget1.setCreatedAt(LocalDateTime.now());
            augBudget1.setUpdatedAt(LocalDateTime.now());
            budgetService.createBudget(augBudget1);
        }

        if (entertainment != null) {
            Budget augBudget2 = new Budget();
            augBudget2.setName("August Entertainment");
            augBudget2.setCategory(entertainment);
            augBudget2.setAmount(new BigDecimal("100.00"));
            augBudget2.setStartDate(aug.withDayOfMonth(1));
            augBudget2.setEndDate(aug.withDayOfMonth(30));
            augBudget2.setPeriod("MONTHLY");
            augBudget2.setSpent(new BigDecimal("0.00"));
            augBudget2.setDescription("August fun budget");
            augBudget2.setStatus("ACTIVE");
            augBudget2.setCreatedAt(LocalDateTime.now());
            augBudget2.setUpdatedAt(LocalDateTime.now());
            budgetService.createBudget(augBudget2);
        }
    }

    private static Category createCategory(CategoryService service, String name, String type, String description, String color) {
        Category c = new Category();
        c.setName(name);
        c.setType(type);
        c.setDescription(description);
        c.setColor(color);
        c.setCreatedAt(LocalDateTime.now());
        c.setUpdatedAt(LocalDateTime.now());
        return service.createCategory(c);
    }

    private static Account createAccount(AccountService service, String name, String type, String currency, BigDecimal balance) {
        Account a = new Account();
        a.setName(name);
        a.setType(type);
        a.setCurrency(currency);
        a.setBalance(balance);
        a.setCreatedAt(LocalDateTime.now());
        a.setUpdatedAt(LocalDateTime.now());
        return service.createAccount(a);
    }

    private static Transaction createTransaction(String description, BigDecimal amount, String type, LocalDate date, String notes, Account account, Category category) {
        Transaction t = new Transaction();
        t.setDescription(description);
        t.setAmount(amount);
        t.setType(type);
        t.setDate(date);
        t.setNotes(notes);
        t.setStatus("COMPLETED");
        t.setAccount(account);
        t.setCategory(category);
        t.setCreatedAt(LocalDateTime.now());
        t.setUpdatedAt(LocalDateTime.now());
        return t;
    }
}