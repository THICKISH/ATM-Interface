# 🏦 Nexus Digital Banking ATM Terminal

A modern, professional, feature-rich, enterprise-grade Java console application built using Object-Oriented Programming (OOP) principles, ANSI colors, Unicode box-drawing borders, ASCII banners, animated progress indicators, security authentication, file persistence, transaction receipt generation, and real-time banking analytics.

Designed for **internship portfolio submission** and **GitHub showcase**.

---

## 🌟 Key Features

### 🎨 Premium User Interface
- **ASCII Art Branding**: Eye-catching ASCII header logo & welcome screen.
- **ANSI Color Palette**: Vibrant console output (Cyan, Gold, Emerald Green, Crimson Red, Magenta).
- **Unicode Box Layouts**: Clean banking-style menu borders (`╔═╗║╚═╝`).
- **Icons & Emojis**: Visual status indicators (`💳 💰 🏦 ✅ ❌ 🔒 📈 ⚡ 📜`).
- **Dynamic Animations**: Smooth progress bars (`[████████░░] 80%`) and spinner loading effects (`🔄`).
- **Session Summaries**: Clear activity report on exit & account logout.

### 🔐 Enterprise Security
- **4-Digit PIN Authentication**: Masked password inputs.
- **Account Lock System**: Automatic lockout after 3 consecutive invalid PIN attempts.
- **PIN Change Workflow**: Requires old PIN verification and double confirmation.
- **Data Masking**: Card numbers (`****-****-****-3456`) and account numbers (`ACC****101`) masked for privacy.

### 💰 Core & Advanced Banking Services
- **Balance Inquiry**: Real-time account balance & daily limit status.
- **Cash Deposit**: Money deposit with note validation and instant receipt.
- **Cash Withdrawal**: Validates account balance, ATM vault cash, and daily limits.
- **Fast Cash Express**: Quick withdrawal options (₹500, ₹1,000, ₹2,000, ₹5,000).
- **Inter-Account Money Transfer**: Transfer funds between registered accounts.
- **Mini Statement**: Displays the last 5 transactions in a formatted ASCII table.
- **Full Transaction History**: Chronological log of all debits, credits, and transfers.
- **Daily Withdrawal Limit**: ₹20,000/day simulation with real-time remaining tracking.
- **ATM Vault Hardware Simulation**: Tracks physical cash reserve inside the ATM vault.

### 📊 Real-Time Analytics & Statistics
- Total Deposits & Total Withdrawals tracking.
- Highest Single Deposit & Highest Single Withdrawal records.
- Total Transaction Count metric.
- Dynamic Security & Financial Literacy Tips (`BankingTipProvider`).

### 🧾 Transaction Receipt & Data Persistence
- **Transaction Receipt System**: Generates a receipt containing:
  - Timestamp
  - Unique Auto-Generated Transaction ID (`TXN-xxxxxxxxxx`)
  - Transaction Type & Amount
  - Post-Transaction Balance
  - Execution Status
- **File Persistence**: Transaction history and account states automatically save to `data/accounts.txt` and `data/transactions.txt`.

---

## 💳 Demo Accounts (Pre-Loaded)

| Card Number | Account Number | PIN | Holder Name | Opening Balance | Account Type |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `1234-5678-9012-3456` | `ACC100101` | `1234` | Alex Morgan | ₹45,500.00 | Savings |
| `9876-5432-1098-7654` | `ACC100102` | `5678` | Sarah Jenkins | ₹82,300.00 | Current |
| `5555-4444-3333-2222` | `ACC100103` | `9999` | David Miller | ₹12,000.00 | Savings |

---

## 🏗️ Project Architecture & OOP Design

```
src/com/bank/atm/
├── model/
│   ├── Account.java        # Account details, PIN security, statistics & daily limits
│   ├── Transaction.java    # Auto-generated TXN ID, timestamp, receipt & file format
│   └── ATMCashVault.java   # Physical ATM cash reserve hardware simulation
├── service/
│   ├── ATMService.java     # Business logic layer (Auth, Deposit, Withdraw, Transfer)
│   ├── DataManager.java    # Persistence manager for text files in data/
│   └── BankingTipProvider.java # Random security tips generator
├── ui/
│   └── ConsoleUI.java      # ANSI color themes, ASCII banners, receipt & menu renderer
└── Main.java               # Controller & main application execution loop
```

---

## 🚀 How to Run

### Option 1: Using Batch Scripts (Windows)
Double-click `build.bat` to compile, then double-click `run.bat` to launch.

### Option 2: Command Line (Windows / Linux / macOS)
```bash
# 1. Compile Java files
javac -encoding UTF-8 -d bin -sourcepath src src/com/bank/atm/Main.java src/com/bank/atm/model/*.java src/com/bank/atm/service/*.java src/com/bank/atm/ui/*.java

# 2. Execute Application
java -Dfile.encoding=UTF-8 -cp bin com.bank.atm.Main
```

---

## 📄 License
Designed for educational & portfolio submission.
