package com.bank.atm.ui;

import com.bank.atm.model.Account;
import com.bank.atm.model.ATMCashVault;
import com.bank.atm.model.Transaction;

import java.io.Console;
import java.util.List;
import java.util.Scanner;

/**
 * High-performance, visually appealing console interface for the Nexus Banking ATM.
 * Includes ANSI color styling, ASCII art banners, unicode box borders,
 * animated progress bars, transaction receipts, and safe user input validation.
 */
public class ConsoleUI {
    // --- ANSI Color Codes ---
    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String DIM    = "\u001B[2m";

    // Standard Colors
    public static final String BLACK   = "\u001B[30m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN    = "\u001B[36m";
    public static final String WHITE   = "\u001B[37m";

    // Bright Colors
    public static final String BRIGHT_RED     = "\u001B[91m";
    public static final String BRIGHT_GREEN   = "\u001B[92m";
    public static final String BRIGHT_YELLOW  = "\u001B[93m";
    public static final String BRIGHT_BLUE    = "\u001B[94m";
    public static final String BRIGHT_MAGENTA = "\u001B[95m";
    public static final String BRIGHT_CYAN    = "\u001B[96m";
    public static final String BRIGHT_WHITE   = "\u001B[97m";

    // Background Colors
    public static final String BG_CYAN   = "\u001B[46m";
    public static final String BG_BLUE   = "\u001B[44m";
    public static final String BG_GREEN  = "\u001B[42m";
    public static final String BG_RED    = "\u001B[41m";

    private final Scanner scanner;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    public void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    // --- Header & Banner Art ---

    public void printWelcomeBanner() {
        System.out.println(BRIGHT_CYAN + BOLD +
            "  ███╗   ██╗███████╗██╗  ██╗██╗   ██╗███████╗    ██████╗  █████╗ ███╗   ██╗██╗  ██╗\n" +
            "  ████╗  ██║██╔════╝╚██╗██╔╝██║   ██║██╔════╝    ██╔══██╗██╔══██╗████╗  ██║██║ ██╔╝\n" +
            "  ██╔██╗ ██║█████╗   ╚███╔╝ ██║   ██║███████╗    ██████╔╝███████║██╔██╗ ██║█████═╝ \n" +
            "  ██║╚██╗██║██╔══╝   ██╔██╗ ██║   ██║╚════██║    ██╔══██╗██╔══██║██║╚██╗██║██╔═██╗ \n" +
            "  ██║ ╚████║███████╗██╔╝ ██╗╚██████╔╝███████║    ██████╔╝██║  ██║██║ ╚████║██║  ██╗\n" +
            "  ╚═╝  ╚═══╝╚══════╝╚═╝  ╚═╝ ╚═════╝ ╚══════╝    ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═══╝╚═╝  ╚═╝" + RESET);
        System.out.println(BRIGHT_YELLOW + "  ═════════════════════════════════════════════════════════════════════════════════" + RESET);
        System.out.println(WHITE + BOLD + "                🏦 WELCOME TO NEXUS DIGITAL BANKING ATM TERMINAL 🏦" + RESET);
        System.out.println(BRIGHT_YELLOW + "  ═════════════════════════════════════════════════════════════════════════════════" + RESET);
    }

    public void printExitBanner() {
        System.out.println();
        System.out.println(BRIGHT_CYAN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_YELLOW + BOLD + "       Thank You for Banking with Nexus Digital Bank! 🏦                      " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + WHITE + "       Please remember to take your card and cash before leaving.               " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_GREEN + "       Have a great day & see you again soon! ✨                                 " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    // --- Loading & Animation FX ---

    public void simulateProgressBar(String taskName, int totalMillis) {
        System.out.print(BRIGHT_CYAN + "\n⏳ " + taskName + " [");
        int width = 25;
        int stepMs = Math.max(10, totalMillis / width);

        for (int i = 0; i <= width; i++) {
            System.out.print(BRIGHT_GREEN + "█" + RESET);
            try {
                Thread.sleep(stepMs);
            } catch (InterruptedException ignored) {}
        }
        System.out.println(BRIGHT_CYAN + "] " + BRIGHT_GREEN + BOLD + "DONE! ✅" + RESET);
        try { Thread.sleep(200); } catch (InterruptedException ignored) {}
    }

    public void simulateSpinner(String taskName, int totalMillis) {
        char[] spinner = {'|', '/', '-', '\\'};
        int iterations = totalMillis / 100;
        System.out.print(BRIGHT_YELLOW + "🔄 " + taskName + "  " + RESET);

        for (int i = 0; i < iterations; i++) {
            System.out.print("\b" + BRIGHT_CYAN + spinner[i % spinner.length]);
            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {}
        }
        System.out.print("\b" + BRIGHT_GREEN + "✅\n" + RESET);
    }

    // --- Notifications & Messages ---

    public void printSuccess(String message) {
        System.out.println(BRIGHT_GREEN + BOLD + "✅ SUCCESS: " + RESET + GREEN + message + RESET);
    }

    public void printWarning(String message) {
        System.out.println(BRIGHT_YELLOW + BOLD + "⚠️ WARNING: " + RESET + YELLOW + message + RESET);
    }

    public void printError(String message) {
        System.out.println(BRIGHT_RED + BOLD + "❌ ERROR: " + RESET + RED + message + RESET);
    }

    public void printInfo(String message) {
        System.out.println(BRIGHT_CYAN + "ℹ️  " + message + RESET);
    }

    public void printTip(String tip) {
        System.out.println(DIM + YELLOW + "┌──────────────────────────────────────────────────────────────────────────────────┐" + RESET);
        System.out.println(DIM + YELLOW + "│ " + tip + RESET);
        System.out.println(DIM + YELLOW + "└──────────────────────────────────────────────────────────────────────────────────┘" + RESET);
    }

    // --- Main Banking Menu ---

    public void printMainMenu(Account account) {
        System.out.println();
        System.out.println(BRIGHT_CYAN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_YELLOW + BOLD + String.format("👤 Customer: %-30s  💳 Account: %-16s", account.getAccountHolder(), account.getMaskedAccountNumber()) + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_GREEN + BOLD + String.format("💰 Balance : ₹%,-28.2f  ⚡ Limit Left: ₹%,-13.2f", account.getBalance(), account.getRemainingDailyLimit()) + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "╠══════════════════════════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + WHITE + BOLD + "                 MAIN BANKING SERVICES MENU                                       " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "╠══════════════════════════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_WHITE + "  [1]  💰 Check Balance           │  [7]  📜 Transaction History          " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_WHITE + "  [2]  📥 Deposit Money           │  [8]  📊 Balance & Account Stats      " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_WHITE + "  [3]  📤 Withdraw Cash           │  [9]  🔒 Change PIN                   " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_WHITE + "  [4]  ⚡ Fast Cash Options       │  [10] 📋 View Account Information     " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_WHITE + "  [5]  💸 Transfer Money (Inter)  │  [11] 🏦 Check ATM Vault Cash         " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_WHITE + "  [6]  🧾 Mini Statement (Last 5) │  [12] 🔄 Switch Account / Logout      " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║                                 │  [13] 🚪 Exit ATM System              " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + RESET);
    }

    public void printFastCashMenu() {
        System.out.println();
        System.out.println(BRIGHT_MAGENTA + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BRIGHT_MAGENTA + "║ " + BRIGHT_YELLOW + BOLD + "             ⚡ FAST CASH EXPRESS SELECTION                 " + BRIGHT_MAGENTA + "║" + RESET);
        System.out.println(BRIGHT_MAGENTA + "╠════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BRIGHT_MAGENTA + "║ " + WHITE + "  [1] ₹500                     │  [3] ₹2,000                 " + BRIGHT_MAGENTA + "║" + RESET);
        System.out.println(BRIGHT_MAGENTA + "║ " + WHITE + "  [2] ₹1,000                   │  [4] ₹5,000                 " + BRIGHT_MAGENTA + "║" + RESET);
        System.out.println(BRIGHT_MAGENTA + "║ " + WHITE + "  [5] Cancel Express Cash                                    " + BRIGHT_MAGENTA + "║" + RESET);
        System.out.println(BRIGHT_MAGENTA + "╚════════════════════════════════════════════════════════════╝" + RESET);
    }

    // --- Receipt System ---

    public void printReceipt(Transaction tx, Account account, String atmId) {
        System.out.println();
        System.out.println(BRIGHT_WHITE + "┌─────────────────────────────────────────────────────────────┐" + RESET);
        System.out.println(BRIGHT_WHITE + "│ " + BRIGHT_YELLOW + BOLD + "              🏦 NEXUS DIGITAL BANK RECEIPT                 " + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "├─────────────────────────────────────────────────────────────┤" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Date & Time : " + WHITE + String.format("%-45s", tx.getTimestamp()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ ATM ID      : " + WHITE + String.format("%-45s", atmId) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Account Holder: " + WHITE + String.format("%-43s", account.getAccountHolder()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Account No. : " + WHITE + String.format("%-45s", account.getMaskedAccountNumber()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Card Number : " + WHITE + String.format("%-45s", account.getMaskedCardNumber()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "├─────────────────────────────────────────────────────────────┤" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Transaction ID: " + BRIGHT_CYAN + String.format("%-43s", tx.getTransactionId()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Type        : " + BRIGHT_YELLOW + String.format("%-45s", tx.getType()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Amount      : " + BRIGHT_GREEN + BOLD + String.format("₹%,-44.2f", tx.getAmount()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Balance Rem.: " + BRIGHT_GREEN + String.format("₹%,-44.2f", tx.getPostBalance()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Description : " + WHITE + String.format("%-45s", tx.getDescription()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "│ Status      : " + BRIGHT_GREEN + BOLD + String.format("%-45s", tx.getStatus()) + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "├─────────────────────────────────────────────────────────────┤" + RESET);
        System.out.println(BRIGHT_WHITE + "│ " + DIM + "        Thank you for choosing Nexus Digital Bank!         " + BRIGHT_WHITE + "│" + RESET);
        System.out.println(BRIGHT_WHITE + "└─────────────────────────────────────────────────────────────┘" + RESET);
        System.out.println();
    }

    // --- Formatted Tables ---

    public void printMiniStatement(List<Transaction> transactions) {
        System.out.println();
        System.out.println(BRIGHT_CYAN + "┌──────────────────────────────────────────────────────────────────────────────────────────────┐" + RESET);
        System.out.println(BRIGHT_CYAN + "│ " + BRIGHT_YELLOW + BOLD + "                                📜 MINI STATEMENT (LAST 5 TRANSACTIONS)                        " + BRIGHT_CYAN + "│" + RESET);
        System.out.println(BRIGHT_CYAN + "├──────────────┬─────────────────────┬──────────────┬───────────────┬───────────────┬──────────┤" + RESET);
        System.out.println(BRIGHT_CYAN + "│ " + WHITE + BOLD + "TXN ID       │ Timestamp           │ Type         │ Amount (₹)    │ Balance (₹)   │ Status   " + BRIGHT_CYAN + "│" + RESET);
        System.out.println(BRIGHT_CYAN + "├──────────────┼─────────────────────┼──────────────┼───────────────┼───────────────┼──────────┤" + RESET);

        if (transactions.isEmpty()) {
            System.out.println(BRIGHT_CYAN + "│ " + YELLOW + "                         No recent transactions found for this account.                       " + BRIGHT_CYAN + "│" + RESET);
        } else {
            int start = Math.max(0, transactions.size() - 5);
            for (int i = transactions.size() - 1; i >= start; i--) {
                Transaction tx = transactions.get(i);
                String amtColor = tx.getType().contains("WITHDRAW") || tx.getType().contains("SENT") ? BRIGHT_RED : BRIGHT_GREEN;
                System.out.println(BRIGHT_CYAN + "│ " +
                        String.format("%-12s │ %-19s │ %-12s │ ",
                                tx.getTransactionId(), tx.getTimestamp(), tx.getType()) +
                        amtColor + String.format("%13.2f", tx.getAmount()) + BRIGHT_CYAN + " │ " +
                        BRIGHT_GREEN + String.format("%13.2f", tx.getPostBalance()) + BRIGHT_CYAN + " │ " +
                        GREEN + String.format("%-8s", tx.getStatus()) + BRIGHT_CYAN + " │" + RESET);
            }
        }

        System.out.println(BRIGHT_CYAN + "└──────────────┴─────────────────────┴──────────────┴───────────────┴───────────────┴──────────┘" + RESET);
    }

    public void printFullTransactionHistory(List<Transaction> transactions) {
        System.out.println();
        System.out.println(BRIGHT_CYAN + "┌──────────────────────────────────────────────────────────────────────────────────────────────┐" + RESET);
        System.out.println(BRIGHT_CYAN + "│ " + BRIGHT_YELLOW + BOLD + "                               📜 COMPLETE TRANSACTION HISTORY                                 " + BRIGHT_CYAN + "│" + RESET);
        System.out.println(BRIGHT_CYAN + "├──────────────┬─────────────────────┬──────────────┬───────────────┬───────────────┬──────────┤" + RESET);
        System.out.println(BRIGHT_CYAN + "│ " + WHITE + BOLD + "TXN ID       │ Timestamp           │ Type         │ Amount (₹)    │ Balance (₹)   │ Status   " + BRIGHT_CYAN + "│" + RESET);
        System.out.println(BRIGHT_CYAN + "├──────────────┼─────────────────────┼──────────────┼───────────────┼───────────────┼──────────┤" + RESET);

        if (transactions.isEmpty()) {
            System.out.println(BRIGHT_CYAN + "│ " + YELLOW + "                         No transaction records found.                                       " + BRIGHT_CYAN + "│" + RESET);
        } else {
            for (int i = transactions.size() - 1; i >= 0; i--) {
                Transaction tx = transactions.get(i);
                String amtColor = tx.getType().contains("WITHDRAW") || tx.getType().contains("SENT") ? BRIGHT_RED : BRIGHT_GREEN;
                System.out.println(BRIGHT_CYAN + "│ " +
                        String.format("%-12s │ %-19s │ %-12s │ ",
                                tx.getTransactionId(), tx.getTimestamp(), tx.getType()) +
                        amtColor + String.format("%13.2f", tx.getAmount()) + BRIGHT_CYAN + " │ " +
                        BRIGHT_GREEN + String.format("%13.2f", tx.getPostBalance()) + BRIGHT_CYAN + " │ " +
                        GREEN + String.format("%-8s", tx.getStatus()) + BRIGHT_CYAN + " │" + RESET);
            }
        }

        System.out.println(BRIGHT_CYAN + "└──────────────┴─────────────────────┴──────────────┴───────────────┴───────────────┴──────────┘" + RESET);
    }

    public void printAccountDetails(Account acc) {
        System.out.println();
        System.out.println(BRIGHT_BLUE + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BRIGHT_BLUE + "║ " + BRIGHT_YELLOW + BOLD + "               📋 ACCOUNT PROFILE INFORMATION               " + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "╠════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BRIGHT_BLUE + "║ Account Holder : " + WHITE + String.format("%-41s", acc.getAccountHolder()) + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "║ Account Number : " + WHITE + String.format("%-41s", acc.getAccountNumber()) + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "║ Card Number    : " + WHITE + String.format("%-41s", acc.getMaskedCardNumber()) + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "║ Account Type   : " + WHITE + String.format("%-41s", acc.getAccountType()) + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "║ Account Status : " + (acc.isLocked() ? BRIGHT_RED + "LOCKED 🔒                                " : BRIGHT_GREEN + "ACTIVE ✅                               ") + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "║ Daily Limit    : " + BRIGHT_YELLOW + String.format("₹%,-41.2f", acc.getDailyLimit()) + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "║ Limit Used     : " + BRIGHT_RED + String.format("₹%,-41.2f", acc.getDailyWithdrawnAmount()) + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "║ Limit Remaining: " + BRIGHT_GREEN + String.format("₹%,-41.2f", acc.getRemainingDailyLimit()) + BRIGHT_BLUE + "║" + RESET);
        System.out.println(BRIGHT_BLUE + "╚════════════════════════════════════════════════════════════╝" + RESET);
    }

    public void printAccountStatistics(Account acc) {
        System.out.println();
        System.out.println(BRIGHT_GREEN + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BRIGHT_GREEN + "║ " + BRIGHT_YELLOW + BOLD + "               📊 ACCOUNT ANALYTICS & STATS                 " + BRIGHT_GREEN + "║" + RESET);
        System.out.println(BRIGHT_GREEN + "╠════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BRIGHT_GREEN + "║ Current Balance   : " + BRIGHT_GREEN + BOLD + String.format("₹%,-39.2f", acc.getBalance()) + BRIGHT_GREEN + "║" + RESET);
        System.out.println(BRIGHT_GREEN + "║ Total Deposits    : " + BRIGHT_GREEN + String.format("₹%,-39.2f", acc.getTotalDeposits()) + BRIGHT_GREEN + "║" + RESET);
        System.out.println(BRIGHT_GREEN + "║ Total Withdrawals : " + BRIGHT_RED + String.format("₹%,-39.2f", acc.getTotalWithdrawals()) + BRIGHT_GREEN + "║" + RESET);
        System.out.println(BRIGHT_GREEN + "║ Highest Deposit   : " + BRIGHT_GREEN + String.format("₹%,-39.2f", acc.getHighestDeposit()) + BRIGHT_GREEN + "║" + RESET);
        System.out.println(BRIGHT_GREEN + "║ Highest Withdrawal: " + BRIGHT_RED + String.format("₹%,-39.2f", acc.getHighestWithdrawal()) + BRIGHT_GREEN + "║" + RESET);
        System.out.println(BRIGHT_GREEN + "║ Total Transactions: " + WHITE + String.format("%-39d", acc.getTransactionHistory().size()) + BRIGHT_GREEN + "║" + RESET);
        System.out.println(BRIGHT_GREEN + "╚════════════════════════════════════════════════════════════╝" + RESET);
    }

    public void printATMVaultStatus(ATMCashVault vault) {
        System.out.println();
        System.out.println(BRIGHT_YELLOW + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BRIGHT_YELLOW + "║ " + BRIGHT_YELLOW + BOLD + "              🏦 ATM HARDWARE & VAULT STATUS                 " + BRIGHT_YELLOW + "║" + RESET);
        System.out.println(BRIGHT_YELLOW + "╠════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BRIGHT_YELLOW + "║ ATM Terminal ID : " + WHITE + String.format("%-41s", vault.getAtmId()) + BRIGHT_YELLOW + "║" + RESET);
        System.out.println(BRIGHT_YELLOW + "║ Terminal Loc.   : " + WHITE + String.format("%-41s", vault.getLocation()) + BRIGHT_YELLOW + "║" + RESET);
        System.out.println(BRIGHT_YELLOW + "║ Available Cash  : " + BRIGHT_GREEN + BOLD + String.format("₹%,-41.2f", vault.getAvailableCash()) + BRIGHT_YELLOW + "║" + RESET);
        System.out.println(BRIGHT_YELLOW + "║ Cash Status     : " + (vault.getAvailableCash() > 50000 ? BRIGHT_GREEN + "HEALTHY ✅                               " : BRIGHT_RED + "LOW CASH WARNING ⚠️                     ") + BRIGHT_YELLOW + "║" + RESET);
        System.out.println(BRIGHT_YELLOW + "╚════════════════════════════════════════════════════════════╝" + RESET);
    }

    public void printSessionSummary(Account account, int sessionTxCount) {
        System.out.println();
        System.out.println(BRIGHT_CYAN + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BRIGHT_CYAN + "║ " + BRIGHT_YELLOW + BOLD + "              📈 ATM SESSION ACTIVITY SUMMARY               " + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "╠════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BRIGHT_CYAN + "║ Account Holder    : " + WHITE + String.format("%-39s", account.getAccountHolder()) + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ Session Tx Count  : " + WHITE + String.format("%-39d", sessionTxCount) + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "║ Closing Balance   : " + BRIGHT_GREEN + BOLD + String.format("₹%,-39.2f", account.getBalance()) + BRIGHT_CYAN + "║" + RESET);
        System.out.println(BRIGHT_CYAN + "╚════════════════════════════════════════════════════════════╝" + RESET);
    }

    // --- Input Validation Helpers ---

    public String readString(String prompt) {
        System.out.print(BRIGHT_WHITE + prompt + RESET);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            System.out.print(BRIGHT_WHITE + prompt + RESET);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Invalid choice! Please enter a valid number.");
            }
        }
    }

    public double readDouble(String prompt) {
        while (true) {
            System.out.print(BRIGHT_WHITE + prompt + RESET);
            String input = scanner.nextLine().trim().replace(",", "");
            try {
                double val = Double.parseDouble(input);
                if (val < 0) {
                    printError("Amount cannot be negative! Please enter a positive value.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                printError("Invalid amount format! Please enter a numeric amount (e.g. 1500.50).");
            }
        }
    }

    public String readPin(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] pinChars = console.readPassword(BRIGHT_YELLOW + prompt + RESET);
            if (pinChars == null) return "";
            return new String(pinChars).trim();
        } else {
            // Fallback for IDE consoles that do not support System.console()
            System.out.print(BRIGHT_YELLOW + prompt + RESET);
            return scanner.nextLine().trim();
        }
    }
}
