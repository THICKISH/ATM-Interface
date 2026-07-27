package com.bank.atm.service;

import com.bank.atm.model.Account;
import com.bank.atm.model.ATMCashVault;
import com.bank.atm.model.Transaction;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles text file data persistence for accounts, transaction history,
 * and physical ATM vault status.
 */
public class DataManager {
    private static final String DATA_DIR = "data";
    private static final String ACCOUNTS_FILE = DATA_DIR + "/accounts.txt";
    private static final String TRANSACTIONS_FILE = DATA_DIR + "/transactions.txt";
    private static final String VAULT_FILE = DATA_DIR + "/atm_vault.txt";

    public DataManager() {
        ensureDataDirectoryExists();
    }

    private void ensureDataDirectoryExists() {
        try {
            Path path = Paths.get(DATA_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            System.err.println("Error creating data directory: " + e.getMessage());
        }
    }

    public Map<String, Account> loadAccounts() {
        Map<String, Account> accounts = new HashMap<>();
        File file = new File(ACCOUNTS_FILE);

        if (!file.exists()) {
            return initializeDefaultAccounts();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    Account acc = Account.fromFileFormat(line);
                    if (acc != null) {
                        accounts.put(acc.getAccountNumber(), acc);
                        // Also map by card number for dual lookup convenience
                        accounts.put(acc.getCardNumber().replace("-", ""), acc);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading accounts file: " + e.getMessage());
            return initializeDefaultAccounts();
        }

        if (accounts.isEmpty()) {
            return initializeDefaultAccounts();
        }

        loadTransactionsForAccounts(accounts);
        return accounts;
    }

    private Map<String, Account> initializeDefaultAccounts() {
        Map<String, Account> accounts = new HashMap<>();

        Account acc1 = new Account("ACC100101", "1234-5678-9012-3456", "Alex Morgan", "1234", 45500.00, "Savings Account");
        Account acc2 = new Account("ACC100102", "9876-5432-1098-7654", "Sarah Jenkins", "5678", 82300.00, "Current Account");
        Account acc3 = new Account("ACC100103", "5555-4444-3333-2222", "David Miller", "9999", 12000.00, "Savings Account");

        // Seed initial transactions
        acc1.deposit(10000.00, "Initial Salary Credit");
        acc1.withdraw(2000.00, "ATM Fast Cash");

        acc2.deposit(25000.00, "Client Business Wire");

        acc3.deposit(5000.00, "Opening Deposit");

        accounts.put(acc1.getAccountNumber(), acc1);
        accounts.put(acc1.getCardNumber().replace("-", ""), acc1);

        accounts.put(acc2.getAccountNumber(), acc2);
        accounts.put(acc2.getCardNumber().replace("-", ""), acc2);

        accounts.put(acc3.getAccountNumber(), acc3);
        accounts.put(acc3.getCardNumber().replace("-", ""), acc3);

        saveAccounts(accounts);
        saveTransactions(accounts);

        return accounts;
    }

    public void saveAccounts(Map<String, Account> accounts) {
        // Collect unique account instances
        Map<String, Account> uniqueAccounts = new HashMap<>();
        for (Account acc : accounts.values()) {
            uniqueAccounts.put(acc.getAccountNumber(), acc);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ACCOUNTS_FILE))) {
            writer.write("# AccountNumber|CardNumber|Holder|PIN|Balance|Type|IsLocked|FailedAttempts|DailyWithdrawn|DailyLimit|TotalDeposits|TotalWithdrawals|HighestDeposit|HighestWithdrawal\n");
            for (Account acc : uniqueAccounts.values()) {
                writer.write(acc.toFileFormat());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving accounts file: " + e.getMessage());
        }
    }

    private void loadTransactionsForAccounts(Map<String, Account> accounts) {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    String[] parts = line.split("\\|", 2);
                    if (parts.length == 2) {
                        String accNum = parts[0];
                        Transaction tx = Transaction.fromFileFormat(parts[1]);
                        if (tx != null && accounts.containsKey(accNum)) {
                            accounts.get(accNum).addTransactionDirect(tx);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading transactions file: " + e.getMessage());
        }
    }

    public void saveTransactions(Map<String, Account> accounts) {
        Map<String, Account> uniqueAccounts = new HashMap<>();
        for (Account acc : accounts.values()) {
            uniqueAccounts.put(acc.getAccountNumber(), acc);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTIONS_FILE))) {
            writer.write("# AccountNumber|TXN_ID|Timestamp|Type|Amount|PostBalance|Description|Status\n");
            for (Account acc : uniqueAccounts.values()) {
                for (Transaction tx : acc.getTransactionHistory()) {
                    writer.write(acc.getAccountNumber() + "|" + tx.toFileFormat());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving transactions file: " + e.getMessage());
        }
    }

    public ATMCashVault loadVaultState() {
        File file = new File(VAULT_FILE);
        if (!file.exists()) {
            ATMCashVault vault = new ATMCashVault("ATM-NX-9042", "Nexus Central Plaza Terminal", 500000.00);
            saveVaultState(vault);
            return vault;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null && !line.startsWith("#")) {
                return ATMCashVault.fromFileFormat(line);
            }
        } catch (Exception e) {
            System.err.println("Error loading vault file: " + e.getMessage());
        }
        return new ATMCashVault("ATM-NX-9042", "Nexus Central Plaza Terminal", 500000.00);
    }

    public void saveVaultState(ATMCashVault vault) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(VAULT_FILE))) {
            writer.write("# ATM_ID|Location|AvailableCash\n");
            writer.write(vault.toFileFormat());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error saving vault file: " + e.getMessage());
        }
    }
}
