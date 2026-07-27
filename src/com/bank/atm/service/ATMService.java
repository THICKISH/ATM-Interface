package com.bank.atm.service;

import com.bank.atm.model.Account;
import com.bank.atm.model.ATMCashVault;
import com.bank.atm.model.Transaction;

import java.util.Map;

/**
 * Service layer coordinating ATM banking logic, security rules,
 * cash dispensing validation, and persistence updates.
 */
public class ATMService {
    private final DataManager dataManager;
    private final Map<String, Account> accounts;
    private final ATMCashVault vault;

    public ATMService() {
        this.dataManager = new DataManager();
        this.accounts = dataManager.loadAccounts();
        this.vault = dataManager.loadVaultState();
    }

    public Account findAccount(String cardOrAccountNumber) {
        if (cardOrAccountNumber == null) return null;
        String cleanInput = cardOrAccountNumber.replace("-", "").trim();
        if (accounts.containsKey(cleanInput)) {
            return accounts.get(cleanInput);
        }
        if (accounts.containsKey(cardOrAccountNumber.trim())) {
            return accounts.get(cardOrAccountNumber.trim());
        }
        return null;
    }

    public enum AuthResult {
        SUCCESS,
        ACCOUNT_NOT_FOUND,
        ACCOUNT_LOCKED,
        INVALID_PIN
    }

    public static class AuthResponse {
        private final AuthResult result;
        private final Account account;
        private final int remainingAttempts;

        public AuthResponse(AuthResult result, Account account, int remainingAttempts) {
            this.result = result;
            this.account = account;
            this.remainingAttempts = remainingAttempts;
        }

        public AuthResult getResult() { return result; }
        public Account getAccount() { return account; }
        public int getRemainingAttempts() { return remainingAttempts; }
    }

    public AuthResponse authenticate(String cardOrAccNumber, String pin) {
        Account acc = findAccount(cardOrAccNumber);
        if (acc == null) {
            return new AuthResponse(AuthResult.ACCOUNT_NOT_FOUND, null, 0);
        }

        if (acc.isLocked()) {
            return new AuthResponse(AuthResult.ACCOUNT_LOCKED, acc, 0);
        }

        boolean valid = acc.validatePin(pin);
        saveChanges();

        if (valid) {
            return new AuthResponse(AuthResult.SUCCESS, acc, 3);
        } else {
            if (acc.isLocked()) {
                return new AuthResponse(AuthResult.ACCOUNT_LOCKED, acc, 0);
            }
            int remaining = Math.max(0, 3 - acc.getFailedAttempts());
            return new AuthResponse(AuthResult.INVALID_PIN, acc, remaining);
        }
    }

    public Transaction deposit(Account account, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be strictly greater than zero.");
        }
        account.deposit(amount, "Cash Deposit at ATM Terminal");
        vault.addCash(amount);
        saveChanges();
        return account.getTransactionHistory().get(account.getTransactionHistory().size() - 1);
    }

    public Transaction withdraw(Account account, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be strictly greater than zero.");
        }
        if (amount % 100 != 0) {
            throw new IllegalArgumentException("Withdrawal amount must be in multiples of ₹100, ₹500, or ₹2000.");
        }
        if (amount > account.getBalance()) {
            throw new IllegalStateException("Insufficient funds in account balance (Available: ₹" + String.format("%,.2f", account.getBalance()) + ")");
        }
        if (!vault.hasEnoughCash(amount)) {
            throw new IllegalStateException("ATM temporary out of cash or vault cash limit exceeded.");
        }

        account.withdraw(amount, "ATM Cash Withdrawal");
        vault.dispenseCash(amount);
        saveChanges();

        return account.getTransactionHistory().get(account.getTransactionHistory().size() - 1);
    }

    public Transaction fastCash(Account account, double amount) {
        return withdraw(account, amount);
    }

    public Transaction transfer(Account sender, String targetInput, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be strictly greater than zero.");
        }
        if (amount > sender.getBalance()) {
            throw new IllegalStateException("Insufficient balance for fund transfer.");
        }

        Account recipient = findAccount(targetInput);
        if (recipient == null) {
            throw new IllegalArgumentException("Target beneficiary account or card number not found.");
        }

        if (recipient.getAccountNumber().equals(sender.getAccountNumber())) {
            throw new IllegalArgumentException("Cannot transfer funds to your own account.");
        }

        sender.addTransferOutTransaction(amount, recipient.getAccountHolder(), recipient.getAccountNumber());
        recipient.addTransferInTransaction(amount, sender.getAccountHolder(), sender.getAccountNumber());

        saveChanges();

        return sender.getTransactionHistory().get(sender.getTransactionHistory().size() - 1);
    }

    public boolean changePin(Account account, String oldPin, String newPin, String confirmPin) {
        if (!account.getPin().equals(oldPin)) {
            throw new IllegalArgumentException("Incorrect current PIN provided.");
        }
        if (newPin == null || !newPin.matches("\\d{4}")) {
            throw new IllegalArgumentException("New PIN must be exactly 4 numeric digits.");
        }
        if (!newPin.equals(confirmPin)) {
            throw new IllegalArgumentException("New PIN and Confirmation PIN do not match.");
        }
        if (newPin.equals(oldPin)) {
            throw new IllegalArgumentException("New PIN cannot be the same as your old PIN.");
        }

        boolean success = account.setPin(newPin);
        if (success) {
            saveChanges();
        }
        return success;
    }

    public void saveChanges() {
        dataManager.saveAccounts(accounts);
        dataManager.saveTransactions(accounts);
        dataManager.saveVaultState(vault);
    }

    public ATMCashVault getVault() {
        return vault;
    }
}
