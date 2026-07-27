package com.bank.atm.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer bank account in the Nexus Banking system.
 * Manages account details, balance, PIN security, daily limits,
 * transaction history, and account metrics.
 */
public class Account {
    private final String accountNumber;
    private final String cardNumber;
    private final String accountHolder;
    private String pin;
    private double balance;
    private final String accountType;
    private boolean isLocked;
    private int failedAttempts;
    private double dailyWithdrawnAmount;
    private double dailyLimit;

    // Statistics tracking
    private double totalDeposits;
    private double totalWithdrawals;
    private double highestDeposit;
    private double highestWithdrawal;

    private final List<Transaction> transactionHistory;

    public Account(String accountNumber, String cardNumber, String accountHolder, String pin, double balance, String accountType) {
        this.accountNumber = accountNumber;
        this.cardNumber = cardNumber;
        this.accountHolder = accountHolder;
        this.pin = pin;
        this.balance = balance;
        this.accountType = accountType;
        this.isLocked = false;
        this.failedAttempts = 0;
        this.dailyWithdrawnAmount = 0.0;
        this.dailyLimit = 20000.0; // Default ₹20,000 daily withdrawal limit
        this.totalDeposits = 0.0;
        this.totalWithdrawals = 0.0;
        this.highestDeposit = 0.0;
        this.highestWithdrawal = 0.0;
        this.transactionHistory = new ArrayList<>();
    }

    public Account(String accountNumber, String cardNumber, String accountHolder, String pin, double balance, 
                   String accountType, boolean isLocked, int failedAttempts, double dailyWithdrawnAmount, 
                   double dailyLimit, double totalDeposits, double totalWithdrawals, 
                   double highestDeposit, double highestWithdrawal) {
        this.accountNumber = accountNumber;
        this.cardNumber = cardNumber;
        this.accountHolder = accountHolder;
        this.pin = pin;
        this.balance = balance;
        this.accountType = accountType;
        this.isLocked = isLocked;
        this.failedAttempts = failedAttempts;
        this.dailyWithdrawnAmount = dailyWithdrawnAmount;
        this.dailyLimit = dailyLimit;
        this.totalDeposits = totalDeposits;
        this.totalWithdrawals = totalWithdrawals;
        this.highestDeposit = highestDeposit;
        this.highestWithdrawal = highestWithdrawal;
        this.transactionHistory = new ArrayList<>();
    }

    // --- Core Operations ---

    public boolean validatePin(String inputPin) {
        if (isLocked) {
            return false;
        }
        if (this.pin.equals(inputPin)) {
            resetFailedAttempts();
            return true;
        } else {
            incrementFailedAttempts();
            return false;
        }
    }

    public void deposit(double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        this.balance += amount;
        this.totalDeposits += amount;
        if (amount > this.highestDeposit) {
            this.highestDeposit = amount;
        }

        Transaction tx = new Transaction("DEPOSIT", amount, this.balance, description, "SUCCESS");
        this.transactionHistory.add(tx);
    }

    public void withdraw(double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (amount > this.balance) {
            throw new IllegalStateException("Insufficient account balance.");
        }
        if ((this.dailyWithdrawnAmount + amount) > this.dailyLimit) {
            throw new IllegalStateException(String.format("Daily limit exceeded. Remaining limit for today: ₹%,.2f", getRemainingDailyLimit()));
        }

        this.balance -= amount;
        this.dailyWithdrawnAmount += amount;
        this.totalWithdrawals += amount;
        if (amount > this.highestWithdrawal) {
            this.highestWithdrawal = amount;
        }

        Transaction tx = new Transaction("WITHDRAWAL", amount, this.balance, description, "SUCCESS");
        this.transactionHistory.add(tx);
    }

    public void addTransferOutTransaction(double amount, String targetAccountHolder, String targetAccNum) {
        this.balance -= amount;
        this.totalWithdrawals += amount;
        if (amount > this.highestWithdrawal) {
            this.highestWithdrawal = amount;
        }
        Transaction tx = new Transaction("TRANSFER_SENT", amount, this.balance, 
                "Transfer to " + targetAccountHolder + " (" + maskString(targetAccNum, 3) + ")", "SUCCESS");
        this.transactionHistory.add(tx);
    }

    public void addTransferInTransaction(double amount, String senderAccountHolder, String senderAccNum) {
        this.balance += amount;
        this.totalDeposits += amount;
        if (amount > this.highestDeposit) {
            this.highestDeposit = amount;
        }
        Transaction tx = new Transaction("TRANSFER_RCVD", amount, this.balance, 
                "Received from " + senderAccountHolder + " (" + maskString(senderAccNum, 3) + ")", "SUCCESS");
        this.transactionHistory.add(tx);
    }

    public boolean setPin(String newPin) {
        if (newPin != null && newPin.matches("\\d{4}")) {
            this.pin = newPin;
            Transaction tx = new Transaction("PIN_CHANGE", 0.0, this.balance, "PIN changed successfully", "SUCCESS");
            this.transactionHistory.add(tx);
            return true;
        }
        return false;
    }

    public void incrementFailedAttempts() {
        this.failedAttempts++;
        if (this.failedAttempts >= 3) {
            this.isLocked = true;
        }
    }

    public void resetFailedAttempts() {
        this.failedAttempts = 0;
    }

    public void unlockAccount() {
        this.isLocked = false;
        this.failedAttempts = 0;
    }

    public double getRemainingDailyLimit() {
        return Math.max(0.0, this.dailyLimit - this.dailyWithdrawnAmount);
    }

    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        String digitsOnly = cardNumber.replace("-", "");
        if (digitsOnly.length() >= 16) {
            return "****-****-****-" + digitsOnly.substring(12);
        }
        return "****-****-****-" + cardNumber.substring(Math.max(0, cardNumber.length() - 4));
    }

    public String getMaskedAccountNumber() {
        if (accountNumber == null || accountNumber.length() < 3) return "ACC***";
        return accountNumber.substring(0, 3) + "****" + accountNumber.substring(Math.max(3, accountNumber.length() - 3));
    }

    private String maskString(String str, int visibleEnd) {
        if (str == null || str.length() <= visibleEnd) return "****";
        return "****" + str.substring(str.length() - visibleEnd);
    }

    // --- Getters & Setters ---

    public String getAccountNumber() { return accountNumber; }
    public String getCardNumber() { return cardNumber; }
    public String getAccountHolder() { return accountHolder; }
    public String getPin() { return pin; }
    public double getBalance() { return balance; }
    public String getAccountType() { return accountType; }
    public boolean isLocked() { return isLocked; }
    public int getFailedAttempts() { return failedAttempts; }
    public double getDailyWithdrawnAmount() { return dailyWithdrawnAmount; }
    public double getDailyLimit() { return dailyLimit; }
    public double getTotalDeposits() { return totalDeposits; }
    public double getTotalWithdrawals() { return totalWithdrawals; }
    public double getHighestDeposit() { return highestDeposit; }
    public double getHighestWithdrawal() { return highestWithdrawal; }
    public List<Transaction> getTransactionHistory() { return transactionHistory; }

    public void addTransactionDirect(Transaction tx) {
        this.transactionHistory.add(tx);
    }

    /**
     * File persistence conversion format.
     */
    public String toFileFormat() {
        return String.join("|",
                accountNumber,
                cardNumber,
                accountHolder,
                pin,
                String.valueOf(balance),
                accountType,
                String.valueOf(isLocked),
                String.valueOf(failedAttempts),
                String.valueOf(dailyWithdrawnAmount),
                String.valueOf(dailyLimit),
                String.valueOf(totalDeposits),
                String.valueOf(totalWithdrawals),
                String.valueOf(highestDeposit),
                String.valueOf(highestWithdrawal)
        );
    }

    public static Account fromFileFormat(String line) {
        String[] p = line.split("\\|");
        if (p.length >= 14) {
            return new Account(
                    p[0], p[1], p[2], p[3],
                    Double.parseDouble(p[4]),
                    p[5],
                    Boolean.parseBoolean(p[6]),
                    Integer.parseInt(p[7]),
                    Double.parseDouble(p[8]),
                    Double.parseDouble(p[9]),
                    Double.parseDouble(p[10]),
                    Double.parseDouble(p[11]),
                    Double.parseDouble(p[12]),
                    Double.parseDouble(p[13])
            );
        }
        return null;
    }
}
