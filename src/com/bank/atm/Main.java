package com.bank.atm;

import com.bank.atm.model.Account;
import com.bank.atm.model.ATMCashVault;
import com.bank.atm.model.Transaction;
import com.bank.atm.service.ATMService;
import com.bank.atm.service.BankingTipProvider;
import com.bank.atm.ui.ConsoleUI;

/**
 * Main Entry Point and Controller for the Nexus Digital Banking ATM Application.
 * Manages the execution lifecycle, authentication workflows, menu dispatches,
 * transaction execution, receipt generation, and session summaries.
 */
public class Main {
    private final ATMService atmService;
    private final ConsoleUI ui;
    private final BankingTipProvider tipProvider;

    public Main() {
        this.atmService = new ATMService();
        this.ui = new ConsoleUI();
        this.tipProvider = new BankingTipProvider();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    public void run() {
        ui.clearScreen();
        ui.printWelcomeBanner();
        ui.simulateSpinner("Initializing Nexus ATM Hardware & Security Modules...", 1000);

        boolean running = true;
        while (running) {
            Account authenticatedAccount = loginWorkflow();
            if (authenticatedAccount == null) {
                // User chose to exit at login screen
                break;
            }

            // Perform banking operations for current session
            boolean switchAccount = sessionLoop(authenticatedAccount);
            if (!switchAccount) {
                running = false;
            }
        }

        ui.printExitBanner();
    }

    private Account loginWorkflow() {
        while (true) {
            System.out.println();
            ui.printTip(tipProvider.getRandomTip());
            System.out.println();
            ui.printInfo("DEFAULT DEMO CARDS FOR PORTFOLIO TESTING:");
            System.out.println(ConsoleUI.DIM + "  • Card: 1234-5678-9012-3456 | PIN: 1234 (Alex Morgan - ₹45,500.00)" + ConsoleUI.RESET);
            System.out.println(ConsoleUI.DIM + "  • Card: 9876-5432-1098-7654 | PIN: 5678 (Sarah Jenkins - ₹82,300.00)" + ConsoleUI.RESET);
            System.out.println(ConsoleUI.DIM + "  • Card: 5555-4444-3333-2222 | PIN: 9999 (David Miller - ₹12,000.00)" + ConsoleUI.RESET);
            System.out.println();

            String cardOrAcc = ui.readString("💳 Please Insert ATM Card / Enter Account Number (or 'exit' to quit): ");
            if (cardOrAcc.equalsIgnoreCase("exit") || cardOrAcc.equalsIgnoreCase("quit")) {
                return null;
            }

            if (cardOrAcc.isEmpty()) {
                ui.printError("Input cannot be empty. Please enter your card or account number.");
                continue;
            }

            // Verify if account exists
            Account targetAccount = atmService.findAccount(cardOrAcc);
            if (targetAccount == null) {
                ui.printError("Invalid Card / Account Number! Account record not found in system.");
                continue;
            }

            if (targetAccount.isLocked()) {
                ui.printError("🔒 ACCOUNT IS LOCKED due to 3 consecutive failed PIN attempts!");
                ui.printWarning("Please visit your nearest Nexus Bank branch with government ID to unlock.");
                continue;
            }

            // PIN authentication (Max 3 attempts)
            boolean authenticated = false;
            for (int attempt = 1; attempt <= 3; attempt++) {
                String pin = ui.readPin("🔒 Enter 4-Digit Security PIN: ");
                ui.simulateSpinner("Verifying Security Credentials...", 600);

                ATMService.AuthResponse response = atmService.authenticate(cardOrAcc, pin);

                if (response.getResult() == ATMService.AuthResult.SUCCESS) {
                    ui.simulateProgressBar("Authenticating Session & Loading Account Profile", 800);
                    ui.printSuccess("Authentication successful! Welcome back, " + targetAccount.getAccountHolder() + "! 🎉");
                    authenticated = true;
                    break;
                } else if (response.getResult() == ATMService.AuthResult.ACCOUNT_LOCKED) {
                    ui.printError("🔒 SECURITY LOCKOUT TRIGGERED! Account locked after 3 failed attempts.");
                    break;
                } else {
                    int remaining = response.getRemainingAttempts();
                    ui.printError("Incorrect PIN! Attempt " + attempt + " of 3 failed. (" + remaining + " attempts remaining)");
                    if (remaining == 0) {
                        ui.printError("🔒 Account locked due to security policy!");
                    }
                }
            }

            if (authenticated) {
                return targetAccount;
            }
        }
    }

    private boolean sessionLoop(Account account) {
        int sessionTxCount = 0;
        boolean sessionActive = true;
        boolean switchAccount = false;

        while (sessionActive) {
            ui.printMainMenu(account);
            int choice = ui.readInt("👉 Select an option (1-13): ");

            switch (choice) {
                case 1: // Check Balance
                    handleCheckBalance(account);
                    break;
                case 2: // Deposit Money
                    if (handleDeposit(account)) sessionTxCount++;
                    break;
                case 3: // Withdraw Cash
                    if (handleWithdraw(account)) sessionTxCount++;
                    break;
                case 4: // Fast Cash
                    if (handleFastCash(account)) sessionTxCount++;
                    break;
                case 5: // Transfer Money
                    if (handleTransfer(account)) sessionTxCount++;
                    break;
                case 6: // Mini Statement
                    ui.printMiniStatement(account.getTransactionHistory());
                    break;
                case 7: // Transaction History
                    ui.printFullTransactionHistory(account.getTransactionHistory());
                    break;
                case 8: // Account Stats
                    ui.printAccountStatistics(account);
                    break;
                case 9: // Change PIN
                    handleChangePin(account);
                    break;
                case 10: // Account Details
                    ui.printAccountDetails(account);
                    break;
                case 11: // ATM Vault Status
                    ui.printATMVaultStatus(atmService.getVault());
                    break;
                case 12: // Logout / Switch Account
                    ui.simulateProgressBar("Ending Current Banking Session", 600);
                    ui.printSessionSummary(account, sessionTxCount);
                    sessionActive = false;
                    switchAccount = true;
                    break;
                case 13: // Exit
                    ui.simulateProgressBar("Closing Session & Printing Summary", 600);
                    ui.printSessionSummary(account, sessionTxCount);
                    sessionActive = false;
                    switchAccount = false;
                    break;
                default:
                    ui.printError("Invalid menu choice! Please select a option between 1 and 13.");
            }

            if (sessionActive) {
                ui.readString("\nPress ENTER to return to the main menu...");
                ui.clearScreen();
            }
        }

        return switchAccount;
    }

    // --- Action Handlers ---

    private void handleCheckBalance(Account account) {
        ui.simulateSpinner("Fetching Real-time Account Balance...", 500);
        System.out.println();
        System.out.println(ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD + "==========================================================" + ConsoleUI.RESET);
        System.out.println(ConsoleUI.BRIGHT_CYAN + "💰 AVAILABLE BALANCE: " + ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD + String.format("₹%,.2f", account.getBalance()) + ConsoleUI.RESET);
        System.out.println(ConsoleUI.BRIGHT_CYAN + "⚡ REMAINING DAILY WITHDRAWAL LIMIT: " + ConsoleUI.BRIGHT_YELLOW + String.format("₹%,.2f", account.getRemainingDailyLimit()) + ConsoleUI.RESET);
        System.out.println(ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD + "==========================================================" + ConsoleUI.RESET);
    }

    private boolean handleDeposit(Account account) {
        System.out.println();
        double amount = ui.readDouble("📥 Enter Deposit Amount (₹): ");

        try {
            ui.simulateSpinner("Validating currency notes & processing deposit...", 1000);
            Transaction tx = atmService.deposit(account, amount);
            ui.printSuccess(String.format("Successfully deposited ₹%,.2f into your account!", amount));
            ui.printReceipt(tx, account, atmService.getVault().getAtmId());
            return true;
        } catch (Exception e) {
            ui.printError(e.getMessage());
            return false;
        }
    }

    private boolean handleWithdraw(Account account) {
        System.out.println();
        ui.printInfo("Allowed denominations: ₹100, ₹500, ₹2000");
        double amount = ui.readDouble("📤 Enter Withdrawal Amount (₹): ");

        try {
            ui.simulateSpinner("Verifying account limit & counting physical cash notes...", 1200);
            Transaction tx = atmService.withdraw(account, amount);
            ui.simulateProgressBar("Dispensing physical currency notes from cash vault", 1000);
            ui.printSuccess(String.format("Cash ₹%,.2f dispensed successfully! Please collect your cash.", amount));
            ui.printReceipt(tx, account, atmService.getVault().getAtmId());
            return true;
        } catch (Exception e) {
            ui.printError(e.getMessage());
            return false;
        }
    }

    private boolean handleFastCash(Account account) {
        ui.printFastCashMenu();
        int option = ui.readInt("👉 Select Fast Cash Option (1-5): ");
        double amount = 0;

        switch (option) {
            case 1: amount = 500; break;
            case 2: amount = 1000; break;
            case 3: amount = 2000; break;
            case 4: amount = 5000; break;
            case 5:
                ui.printInfo("Fast Cash cancelled.");
                return false;
            default:
                ui.printError("Invalid Fast Cash option!");
                return false;
        }

        try {
            ui.simulateSpinner("Processing Fast Cash request for ₹" + (int)amount + "...", 1000);
            Transaction tx = atmService.fastCash(account, amount);
            ui.simulateProgressBar("Dispensing Fast Cash notes", 800);
            ui.printSuccess(String.format("Fast Cash ₹%,.2f dispensed! Please collect your cash.", amount));
            ui.printReceipt(tx, account, atmService.getVault().getAtmId());
            return true;
        } catch (Exception e) {
            ui.printError(e.getMessage());
            return false;
        }
    }

    private boolean handleTransfer(Account sender) {
        System.out.println();
        String targetInput = ui.readString("💸 Enter Beneficiary Account Number or Card Number: ");
        double amount = ui.readDouble("💸 Enter Transfer Amount (₹): ");

        try {
            ui.simulateSpinner("Verifying beneficiary account details...", 800);
            Account recipient = atmService.findAccount(targetInput);
            if (recipient == null) {
                ui.printError("Beneficiary account not found in system.");
                return false;
            }

            ui.printInfo("Beneficiary Found: " + recipient.getAccountHolder() + " (" + recipient.getMaskedAccountNumber() + ")");
            String confirm = ui.readString("Confirm transfer of ₹" + String.format("%,.2f", amount) + " to " + recipient.getAccountHolder() + "? (Y/N): ");

            if (!confirm.equalsIgnoreCase("Y")) {
                ui.printWarning("Fund transfer operation cancelled by user.");
                return false;
            }

            ui.simulateSpinner("Processing Inter-bank Funds Transfer...", 1200);
            Transaction tx = atmService.transfer(sender, targetInput, amount);
            ui.printSuccess(String.format("Transferred ₹%,.2f to %s successfully!", amount, recipient.getAccountHolder()));
            ui.printReceipt(tx, sender, atmService.getVault().getAtmId());
            return true;
        } catch (Exception e) {
            ui.printError(e.getMessage());
            return false;
        }
    }

    private void handleChangePin(Account account) {
        System.out.println();
        String oldPin = ui.readPin("🔒 Enter Current 4-Digit PIN: ");
        String newPin = ui.readPin("🔒 Enter New 4-Digit PIN: ");
        String confirmPin = ui.readPin("🔒 Confirm New 4-Digit PIN: ");

        try {
            ui.simulateSpinner("Updating security keys & encrypting PIN...", 1000);
            boolean success = atmService.changePin(account, oldPin, newPin, confirmPin);
            if (success) {
                ui.printSuccess("Security PIN updated successfully! Use your new PIN for future logins.");
            }
        } catch (Exception e) {
            ui.printError(e.getMessage());
        }
    }
}
