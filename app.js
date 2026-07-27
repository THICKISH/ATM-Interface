/* ==========================================================================
   NEXUS DIGITAL BANKING ATM - INTERACTIVE LOGIC & STATE ENGINE
   ========================================================================== */

// --- Default Seed Accounts ---
const DEFAULT_ACCOUNTS = {
    "1234567890123456": {
        accountNumber: "ACC100101",
        cardNumber: "1234-5678-9012-3456",
        accountHolder: "Alex Morgan",
        pin: "1234",
        balance: 45500.00,
        accountType: "Savings Account",
        isLocked: false,
        failedAttempts: 0,
        dailyWithdrawnAmount: 0.00,
        dailyLimit: 20000.00,
        totalDeposits: 45500.00,
        totalWithdrawals: 0.00,
        highestDeposit: 45500.00,
        highestWithdrawal: 0.00,
        history: [
            { id: "TXN-8492049102", timestamp: "2026-07-23 09:15:00", type: "DEPOSIT", amount: 45500.00, postBalance: 45500.00, desc: "Opening Salary Deposit", status: "SUCCESS" }
        ]
    },
    "9876543210987654": {
        accountNumber: "ACC100102",
        cardNumber: "9876-5432-1098-7654",
        accountHolder: "Sarah Jenkins",
        pin: "5678",
        balance: 82300.00,
        accountType: "Current Account",
        isLocked: false,
        failedAttempts: 0,
        dailyWithdrawnAmount: 0.00,
        dailyLimit: 20000.00,
        totalDeposits: 82300.00,
        totalWithdrawals: 0.00,
        highestDeposit: 82300.00,
        highestWithdrawal: 0.00,
        history: [
            { id: "TXN-7391029301", timestamp: "2026-07-23 08:30:00", type: "DEPOSIT", amount: 82300.00, postBalance: 82300.00, desc: "Client Business Wire", status: "SUCCESS" }
        ]
    },
    "5555444433332222": {
        accountNumber: "ACC100103",
        cardNumber: "5555-4444-3333-2222",
        accountHolder: "David Miller",
        pin: "9999",
        balance: 12000.00,
        accountType: "Savings Account",
        isLocked: false,
        failedAttempts: 0,
        dailyWithdrawnAmount: 0.00,
        dailyLimit: 20000.00,
        totalDeposits: 12000.00,
        totalWithdrawals: 0.00,
        highestDeposit: 12000.00,
        highestWithdrawal: 0.00,
        history: [
            { id: "TXN-9102938472", timestamp: "2026-07-22 14:20:00", type: "DEPOSIT", amount: 12000.00, postBalance: 12000.00, desc: "Opening Deposit", status: "SUCCESS" }
        ]
    }
};

const BANKING_TIPS = [
    "💡 Security Tip: Always shield the keypad with your hand while entering your 4-digit PIN.",
    "💡 Security Tip: Never share your PIN, OTP, or CVV with anyone, even bank staff.",
    "💡 Financial Tip: Maintain an emergency buffer of 3-6 months worth of living expenses.",
    "💡 Banking Tip: Check your mini-statement regularly to track unauthorized transactions.",
    "💡 Security Tip: Ensure no stranger is standing too close while using the ATM terminal.",
    "💡 Smart Tip: Set up instant SMS and email alerts for all banking debit transactions.",
    "💡 Financial Tip: Consider splitting your savings into high-yield automated recurring deposits.",
    "💡 Security Tip: Change your ATM PIN every 60-90 days for optimal account security.",
    "💡 Banking Tip: Always wait for the welcome screen to reappear before stepping away.",
    "💡 Security Tip: Beware of suspicious devices or loose card slots on the ATM machine."
];

// --- Global Application State ---
let accounts = loadAccountsFromStorage();
let currentAccount = null;
let currentScreen = "WELCOME"; // WELCOME, PIN_INPUT, MAIN_MENU, DEPOSIT_INPUT, WITHDRAW_INPUT, TRANSFER_ACC_INPUT, TRANSFER_AMT_INPUT, PIN_CHANGE_OLD, PIN_CHANGE_NEW, PIN_CHANGE_CONFIRM
let inputBuffer = "";
let transferTargetAccount = null;
let pinChangeStep = { old: "", new: "", confirm: "" };
let sessionTxCount = 0;
let lastReceipt = null;

// Audio Synthesizer
let audioEnabled = true;
const audioCtx = new (window.AudioContext || window.webkitAudioContext)();

function playSound(type) {
    if (!audioEnabled) return;
    try {
        const osc = audioCtx.createOscillator();
        const gain = audioCtx.createGain();
        osc.connect(gain);
        gain.connect(audioCtx.destination);

        const now = audioCtx.currentTime;
        if (type === 'beep') {
            osc.frequency.setValueAtTime(800, now);
            gain.gain.setValueAtTime(0.1, now);
            gain.gain.exponentialRampToValueAtTime(0.001, now + 0.08);
            osc.start(now);
            osc.stop(now + 0.08);
        } else if (type === 'success') {
            osc.frequency.setValueAtTime(523.25, now);
            osc.frequency.exponentialRampToValueAtTime(1046.50, now + 0.2);
            gain.gain.setValueAtTime(0.15, now);
            gain.gain.exponentialRampToValueAtTime(0.001, now + 0.25);
            osc.start(now);
            osc.stop(now + 0.25);
        } else if (type === 'error') {
            osc.frequency.setValueAtTime(220, now);
            osc.frequency.setValueAtTime(160, now + 0.1);
            gain.gain.setValueAtTime(0.2, now);
            gain.gain.exponentialRampToValueAtTime(0.001, now + 0.3);
            osc.start(now);
            osc.stop(now + 0.3);
        } else if (type === 'cash') {
            osc.type = 'sawtooth';
            osc.frequency.setValueAtTime(300, now);
            gain.gain.setValueAtTime(0.1, now);
            gain.gain.exponentialRampToValueAtTime(0.001, now + 0.4);
            osc.start(now);
            osc.stop(now + 0.4);
        }
    } catch (e) {
        console.log("Audio not allowed yet:", e);
    }
}

function toggleAudio() {
    audioEnabled = !audioEnabled;
    const btn = document.getElementById("audio-toggle");
    if (audioEnabled) {
        btn.innerText = "🔊 SOUND";
        btn.style.color = "#00ff88";
    } else {
        btn.innerText = "🔇 MUTED";
        btn.style.color = "#ff3366";
    }
}

// Storage helpers
function loadAccountsFromStorage() {
    const saved = localStorage.getItem("NEXUS_ATM_ACCOUNTS");
    if (saved) {
        try {
            return JSON.parse(saved);
        } catch (e) {
            console.error("Failed to parse storage:", e);
        }
    }
    return JSON.parse(JSON.stringify(DEFAULT_ACCOUNTS));
}

function saveAccountsToStorage() {
    localStorage.setItem("NEXUS_ATM_ACCOUNTS", JSON.stringify(accounts));
}

// Initializer
document.addEventListener("DOMContentLoaded", () => {
    renderScreen();
});

// Keypad Input Handler
function pressKey(key) {
    playSound('beep');

    if (key === 'CANCEL') {
        if (currentScreen === 'WELCOME') return;
        renderScreenMessage("⚠️ Operation Cancelled", "Returning to welcome screen...", () => {
            ejectCard();
        });
        return;
    }

    if (key === 'CLEAR') {
        inputBuffer = "";
        updateDisplayBuffer();
        return;
    }

    if (currentScreen === 'PIN_INPUT') {
        if (key === 'ENTER') {
            handlePinSubmit();
        } else if (inputBuffer.length < 4 && !isNaN(key)) {
            inputBuffer += key;
            updateDisplayBuffer();
        }
    } else if (currentScreen === 'DEPOSIT_INPUT') {
        if (key === 'ENTER') {
            handleDepositSubmit();
        } else if (!isNaN(key) && inputBuffer.length < 7) {
            inputBuffer += key;
            updateDisplayBuffer();
        }
    } else if (currentScreen === 'WITHDRAW_INPUT') {
        if (key === 'ENTER') {
            handleWithdrawSubmit();
        } else if (!isNaN(key) && inputBuffer.length < 6) {
            inputBuffer += key;
            updateDisplayBuffer();
        }
    } else if (currentScreen === 'TRANSFER_AMT_INPUT') {
        if (key === 'ENTER') {
            handleTransferSubmit();
        } else if (!isNaN(key) && inputBuffer.length < 6) {
            inputBuffer += key;
            updateDisplayBuffer();
        }
    } else if (currentScreen.startsWith('PIN_CHANGE')) {
        if (key === 'ENTER') {
            handlePinChangeStep();
        } else if (inputBuffer.length < 4 && !isNaN(key)) {
            inputBuffer += key;
            updateDisplayBuffer();
        }
    }
}

function updateDisplayBuffer() {
    const el = document.getElementById("input-buffer-text");
    if (el) {
        if (currentScreen === 'PIN_INPUT' || currentScreen.startsWith('PIN_CHANGE')) {
            el.innerText = "•".repeat(inputBuffer.length) + "_".repeat(4 - inputBuffer.length);
        } else {
            el.innerText = inputBuffer ? "₹ " + Number(inputBuffer).toLocaleString() : "₹ 0";
        }
    }
}

// Modal Handlers
function openCardSelectionModal() {
    document.getElementById("card-modal").classList.add("active");
}

function closeModal(id) {
    document.getElementById(id).classList.remove("active");
}

function selectCard(cardNumber, pin) {
    closeModal("card-modal");
    insertCard(cardNumber);
}

function selectCustomCard() {
    const val = document.getElementById("custom-card-input").value.trim().replace(/-/g, "");
    if (!val) return;
    closeModal("card-modal");
    insertCard(val);
}

function insertCard(cardNumberRaw) {
    const cleanNum = cardNumberRaw.replace(/-/g, "");
    let acc = accounts[cleanNum];

    // Dual lookup by account number
    if (!acc) {
        for (let k in accounts) {
            if (accounts[k].accountNumber === cardNumberRaw) {
                acc = accounts[k];
                break;
            }
        }
    }

    if (!acc) {
        alert("Card or Account Number not recognized!");
        return;
    }

    currentAccount = acc;
    inputBuffer = "";
    currentScreen = "PIN_INPUT";

    // Hardware indicator UI
    document.getElementById("card-indicator").classList.add("active");
    document.getElementById("inserted-card-name").innerText = acc.accountHolder.toUpperCase();
    document.getElementById("card-slot-light").style.backgroundColor = "#00ff88";

    renderScreen();
}

function ejectCard() {
    currentAccount = null;
    currentScreen = "WELCOME";
    inputBuffer = "";
    document.getElementById("card-indicator").classList.remove("active");
    document.getElementById("card-slot-light").style.backgroundColor = "#00f0ff";
    renderScreen();
}

// PIN Authentication
function handlePinSubmit() {
    if (!currentAccount) return;

    if (currentAccount.isLocked) {
        playSound('error');
        renderScreenMessage("🔒 ACCOUNT IS LOCKED", "Account locked due to 3 failed attempts. Please contact branch.");
        return;
    }

    showLoadingAnimation("Verifying Encrypted PIN Credentials...", 800, () => {
        if (inputBuffer === currentAccount.pin) {
            playSound('success');
            currentAccount.failedAttempts = 0;
            currentScreen = "MAIN_MENU";
            sessionTxCount = 0;
            saveAccountsToStorage();
            renderScreen();
        } else {
            playSound('error');
            currentAccount.failedAttempts = (currentAccount.failedAttempts || 0) + 1;
            if (currentAccount.failedAttempts >= 3) {
                currentAccount.isLocked = true;
                saveAccountsToStorage();
                renderScreenMessage("🔒 SECURITY LOCKOUT", "Account locked due to 3 consecutive wrong PIN attempts!");
            } else {
                saveAccountsToStorage();
                const rem = 3 - currentAccount.failedAttempts;
                inputBuffer = "";
                renderScreenMessage("❌ INCORRECT PIN", `Invalid PIN! ${rem} attempt(s) remaining.`, () => {
                    currentScreen = "PIN_INPUT";
                    renderScreen();
                });
            }
        }
    });
}

// Deposit Logic
function handleDepositSubmit() {
    const amt = parseFloat(inputBuffer);
    if (isNaN(amt) || amt <= 0) {
        playSound('error');
        alert("Please enter a valid deposit amount!");
        return;
    }

    showLoadingAnimation("Counting notes & crediting account balance...", 1000, () => {
        playSound('success');
        currentAccount.balance += amt;
        currentAccount.totalDeposits = (currentAccount.totalDeposits || 0) + amt;
        if (amt > (currentAccount.highestDeposit || 0)) currentAccount.highestDeposit = amt;

        const tx = createTransaction("DEPOSIT", amt, currentAccount.balance, "Cash Deposit at ATM");
        currentAccount.history.push(tx);
        sessionTxCount++;
        saveAccountsToStorage();

        lastReceipt = tx;
        triggerReceiptDispenser();

        renderScreenMessage("✅ DEPOSIT SUCCESSFUL", `Successfully deposited ₹${amt.toLocaleString()} into your account!`, () => {
            currentScreen = "MAIN_MENU";
            renderScreen();
        });
    });
}

// Withdrawal Logic
function handleWithdrawSubmit() {
    const amt = parseFloat(inputBuffer);
    if (isNaN(amt) || amt <= 0) {
        playSound('error');
        alert("Please enter a valid withdrawal amount!");
        return;
    }

    if (amt % 100 !== 0) {
        playSound('error');
        renderScreenMessage("⚠️ INVALID DENOMINATION", "Amount must be in multiples of ₹100, ₹500, or ₹2000.", () => {
            inputBuffer = "";
            renderScreen();
        });
        return;
    }

    if (amt > currentAccount.balance) {
        playSound('error');
        renderScreenMessage("❌ INSUFFICIENT FUNDS", `Available balance is ₹${currentAccount.balance.toLocaleString()}`, () => {
            inputBuffer = "";
            renderScreen();
        });
        return;
    }

    const dailyRem = (currentAccount.dailyLimit || 20000) - (currentAccount.dailyWithdrawnAmount || 0);
    if (amt > dailyRem) {
        playSound('error');
        renderScreenMessage("⚠️ DAILY LIMIT EXCEEDED", `Remaining daily limit for today is ₹${dailyRem.toLocaleString()}`, () => {
            inputBuffer = "";
            renderScreen();
        });
        return;
    }

    showLoadingAnimation("Counting notes & dispensing cash...", 1200, () => {
        playSound('cash');
        currentAccount.balance -= amt;
        currentAccount.dailyWithdrawnAmount = (currentAccount.dailyWithdrawnAmount || 0) + amt;
        currentAccount.totalWithdrawals = (currentAccount.totalWithdrawals || 0) + amt;
        if (amt > (currentAccount.highestWithdrawal || 0)) currentAccount.highestWithdrawal = amt;

        const tx = createTransaction("WITHDRAWAL", amt, currentAccount.balance, "ATM Cash Withdrawal");
        currentAccount.history.push(tx);
        sessionTxCount++;
        saveAccountsToStorage();

        lastReceipt = tx;
        triggerCashDispenser();
        triggerReceiptDispenser();

        renderScreenMessage("💵 CASH DISPENSED", `Please collect your cash ₹${amt.toLocaleString()} from the cash slot!`, () => {
            currentScreen = "MAIN_MENU";
            renderScreen();
        });
    });
}

// Fast Cash Express
function processFastCash(amt) {
    inputBuffer = String(amt);
    handleWithdrawSubmit();
}

// Transfer Logic
function selectTransferRecipient(accKey) {
    transferTargetAccount = accounts[accKey];
    inputBuffer = "";
    currentScreen = "TRANSFER_AMT_INPUT";
    renderScreen();
}

function handleTransferSubmit() {
    const amt = parseFloat(inputBuffer);
    if (isNaN(amt) || amt <= 0 || !transferTargetAccount) return;

    if (amt > currentAccount.balance) {
        playSound('error');
        renderScreenMessage("❌ INSUFFICIENT BALANCE", `Transfer amount exceeds available balance.`, () => {
            inputBuffer = "";
            renderScreen();
        });
        return;
    }

    showLoadingAnimation("Processing Inter-bank Funds Transfer...", 1000, () => {
        playSound('success');
        currentAccount.balance -= amt;
        transferTargetAccount.balance += amt;

        const txOut = createTransaction("TRANSFER_SENT", amt, currentAccount.balance, `Transfer to ${transferTargetAccount.accountHolder}`);
        const txIn = createTransaction("TRANSFER_RCVD", amt, transferTargetAccount.balance, `Received from ${currentAccount.accountHolder}`);

        currentAccount.history.push(txOut);
        transferTargetAccount.history.push(txIn);

        sessionTxCount++;
        saveAccountsToStorage();

        lastReceipt = txOut;
        triggerReceiptDispenser();

        renderScreenMessage("💸 TRANSFER SUCCESSFUL", `Transferred ₹${amt.toLocaleString()} to ${transferTargetAccount.accountHolder} successfully!`, () => {
            currentScreen = "MAIN_MENU";
            renderScreen();
        });
    });
}

// PIN Change Logic
function handlePinChangeStep() {
    if (currentScreen === 'PIN_CHANGE_OLD') {
        if (inputBuffer !== currentAccount.pin) {
            playSound('error');
            renderScreenMessage("❌ INCORRECT CURRENT PIN", "Current PIN validation failed.", () => {
                currentScreen = "MAIN_MENU";
                renderScreen();
            });
            return;
        }
        pinChangeStep.old = inputBuffer;
        inputBuffer = "";
        currentScreen = "PIN_CHANGE_NEW";
        renderScreen();
    } else if (currentScreen === 'PIN_CHANGE_NEW') {
        if (inputBuffer.length !== 4) return;
        pinChangeStep.new = inputBuffer;
        inputBuffer = "";
        currentScreen = "PIN_CHANGE_CONFIRM";
        renderScreen();
    } else if (currentScreen === 'PIN_CHANGE_CONFIRM') {
        if (inputBuffer !== pinChangeStep.new) {
            playSound('error');
            renderScreenMessage("❌ PIN MISMATCH", "New PIN and Confirm PIN do not match.", () => {
                currentScreen = "MAIN_MENU";
                renderScreen();
            });
            return;
        }
        currentAccount.pin = pinChangeStep.new;
        saveAccountsToStorage();
        playSound('success');
        renderScreenMessage("🔒 PIN UPDATED", "Security PIN changed successfully!", () => {
            currentScreen = "MAIN_MENU";
            renderScreen();
        });
    }
}

// Transaction Creator
function createTransaction(type, amount, postBalance, desc) {
    const id = "TXN-" + Math.floor(1000000000 + Math.random() * 9000000000);
    const now = new Date();
    const ts = now.toISOString().replace("T", " ").substring(0, 19);
    return { id, timestamp: ts, type, amount, postBalance, desc, status: "SUCCESS" };
}

// Slot Animations
function triggerCashDispenser() {
    const cashEl = document.getElementById("dispensing-cash");
    const lightEl = document.getElementById("cash-slot-light");
    cashEl.classList.add("active");
    lightEl.style.backgroundColor = "#00ff88";

    setTimeout(() => {
        cashEl.classList.remove("active");
        lightEl.style.backgroundColor = "#00f0ff";
    }, 4000);
}

function triggerReceiptDispenser() {
    const rEl = document.getElementById("printed-receipt-preview");
    const lightEl = document.getElementById("receipt-slot-light");
    rEl.classList.add("active");
    lightEl.style.backgroundColor = "#ffb700";

    setTimeout(() => {
        rEl.classList.remove("active");
        lightEl.style.backgroundColor = "#00f0ff";
    }, 6000);
}

function viewReceiptModal() {
    if (!lastReceipt || !currentAccount) return;
    const paper = document.getElementById("receipt-content");
    paper.innerText = 
`=============================================================
               🏦 NEXUS DIGITAL BANK RECEIPT
=============================================================
Date & Time    : ${lastReceipt.timestamp}
ATM Terminal ID: ATM-NX-9042 (Nexus Plaza)
Account Holder : ${currentAccount.accountHolder}
Account Number : ${currentAccount.accountNumber}
Card Number    : ****-****-****-${currentAccount.cardNumber.slice(-4)}
-------------------------------------------------------------
Transaction ID : ${lastReceipt.id}
Type           : ${lastReceipt.type}
Amount         : ₹${lastReceipt.amount.toLocaleString('en-IN', {minimumFractionDigits: 2})}
Balance Rem.   : ₹${lastReceipt.postBalance.toLocaleString('en-IN', {minimumFractionDigits: 2})}
Description    : ${lastReceipt.desc}
Status         : ${lastReceipt.status}
-------------------------------------------------------------
          Thank you for choosing Nexus Digital Bank!
=============================================================`;
    document.getElementById("receipt-modal").classList.add("active");
}

// UI Screen Renderer Engine
function renderScreen() {
    const sc = document.getElementById("screen-content");
    let html = "";

    const randomTip = BANKING_TIPS[Math.floor(Math.random() * BANKING_TIPS.length)];

    switch (currentScreen) {
        case "WELCOME":
            html = `
                <div class="ascii-banner">
  ███╗   ██╗███████╗██╗  ██╗██╗   ██╗███████╗    ██████╗  █████╗ ███╗   ██╗██╗  ██╗
  ████╗  ██║██╔════╝╚██╗██╔╝██║   ██║██╔════╝    ██╔══██╗██╔══██╗████╗  ██║██║ ██╔╝
  ██╔██╗ ██║█████╗   ╚███╔╝ ██║   ██║███████╗    ██████╔╝███████║██╔██╗ ██║█████═╝ 
  ██║╚██╗██║██╔══╝   ██╔██╗ ██║   ██║╚════██║    ██╔══██╗██╔══██║██║╚██╗██║██╔═██╗ 
  ██║ ╚████║███████╗██╔╝ ██╗╚██████╔╝███████║    ██████╔╝██║  ██║██║ ╚████║██║  ██╗
                </div>
                <div class="terminal-title">🏦 WELCOME TO NEXUS DIGITAL BANKING ATM TERMINAL</div>
                <div class="tip-box">${randomTip}</div>
                <div style="text-align: center; margin: 20px 0;">
                    <p style="color: var(--neon-cyan); font-size: 1.1rem; margin-bottom: 12px;">CARD READER READY</p>
                    <p style="color: var(--text-dim); font-size: 0.9rem;">Please click on the <strong>💳 CARD SLOT</strong> below to insert your ATM card.</p>
                </div>
                <div style="text-align: center;">
                    <button class="menu-btn" onclick="openCardSelectionModal()" style="margin: 0 auto; display: inline-flex;">
                        💳 SELECT DEMO ATM CARD
                    </button>
                </div>
            `;
            break;

        case "PIN_INPUT":
            html = `
                <div class="terminal-title">🔒 SECURITY PIN AUTHENTICATION</div>
                <div class="customer-info-bar">
                    <span class="name">Holder: ${currentAccount.accountHolder}</span>
                    <span class="acc">Card: ****-****-****-${currentAccount.cardNumber.slice(-4)}</span>
                </div>
                <p style="color: var(--text-white); text-align: center; margin-bottom: 10px;">Please enter your 4-Digit Security PIN using the keypad below:</p>
                <div class="pin-display-box" id="input-buffer-text">_ _ _ _</div>
                <p style="color: var(--text-dim); text-align: center; font-size: 0.8rem;">Press [ENTER] on keypad when done or [CANCEL] to eject card.</p>
            `;
            break;

        case "MAIN_MENU":
            const remLimit = (currentAccount.dailyLimit || 20000) - (currentAccount.dailyWithdrawnAmount || 0);
            html = `
                <div class="customer-info-bar">
                    <span class="name">👤 ${currentAccount.accountHolder}</span>
                    <span class="acc">💳 ${currentAccount.accountNumber}</span>
                    <span class="bal">💰 ₹${currentAccount.balance.toLocaleString('en-IN', {minimumFractionDigits: 2})}</span>
                </div>
                <div class="menu-grid">
                    <button class="menu-btn" onclick="setScreen('BALANCE_VIEW')"><span class="icon">💰</span> Check Balance</button>
                    <button class="menu-btn" onclick="setScreen('DEPOSIT_INPUT')"><span class="icon">📥</span> Deposit Money</button>
                    <button class="menu-btn" onclick="setScreen('WITHDRAW_INPUT')"><span class="icon">📤</span> Withdraw Cash</button>
                    <button class="menu-btn" onclick="setScreen('FAST_CASH_MENU')"><span class="icon">⚡</span> Fast Cash Express</button>
                    <button class="menu-btn" onclick="setScreen('TRANSFER_ACC_INPUT')"><span class="icon">💸</span> Transfer Funds</button>
                    <button class="menu-btn" onclick="setScreen('STATEMENT_VIEW')"><span class="icon">📜</span> Mini Statement</button>
                    <button class="menu-btn" onclick="setScreen('HISTORY_VIEW')"><span class="icon">📋</span> Full Txn History</button>
                    <button class="menu-btn" onclick="setScreen('STATS_VIEW')"><span class="icon">📊</span> Analytics & Stats</button>
                    <button class="menu-btn" onclick="setScreen('PIN_CHANGE_OLD')"><span class="icon">🔒</span> Change PIN</button>
                    <button class="menu-btn" onclick="setScreen('ACCOUNT_INFO_VIEW')"><span class="icon">👤</span> Account Info</button>
                    <button class="menu-btn" onclick="setScreen('VAULT_STATUS_VIEW')"><span class="icon">🏦</span> ATM Vault Cash</button>
                    <button class="menu-btn logout-btn" onclick="ejectCard()"><span class="icon">🚪</span> Logout / Exit</button>
                </div>
            `;
            break;

        case "BALANCE_VIEW":
            const dailyLeft = (currentAccount.dailyLimit || 20000) - (currentAccount.dailyWithdrawnAmount || 0);
            html = `
                <div class="terminal-title">💰 ACCOUNT BALANCE INQUIRY</div>
                <div style="background: rgba(0,255,136,0.1); border: 2px solid var(--neon-green); border-radius: 12px; padding: 24px; text-align: center; margin: 20px 0;">
                    <p style="color: var(--text-dim); font-size: 0.9rem;">CURRENT AVAILABLE BALANCE</p>
                    <p style="color: var(--neon-green); font-size: 2.2rem; font-weight: 800; margin: 10px 0;">₹ ${currentAccount.balance.toLocaleString('en-IN', {minimumFractionDigits: 2})}</p>
                    <p style="color: var(--neon-yellow); font-size: 0.9rem;">Remaining Daily Withdrawal Limit: ₹ ${dailyLeft.toLocaleString('en-IN', {minimumFractionDigits: 2})}</p>
                </div>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Back to Main Menu</button>
            `;
            break;

        case "DEPOSIT_INPUT":
            html = `
                <div class="terminal-title">📥 CASH DEPOSIT</div>
                <p style="color: var(--text-white); text-align: center;">Enter deposit amount using keypad:</p>
                <div class="amount-display-box" id="input-buffer-text">₹ 0</div>
                <p style="color: var(--text-dim); text-align: center; font-size: 0.8rem; margin-bottom: 16px;">Press [ENTER] to confirm deposit or [CLEAR] to reset.</p>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Cancel & Return</button>
            `;
            break;

        case "WITHDRAW_INPUT":
            html = `
                <div class="terminal-title">📤 CASH WITHDRAWAL</div>
                <p style="color: var(--text-white); text-align: center;">Allowed notes: ₹100, ₹500, ₹2000. Enter amount:</p>
                <div class="amount-display-box" id="input-buffer-text">₹ 0</div>
                <p style="color: var(--text-dim); text-align: center; font-size: 0.8rem; margin-bottom: 16px;">Press [ENTER] to dispense cash.</p>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Cancel & Return</button>
            `;
            break;

        case "FAST_CASH_MENU":
            html = `
                <div class="terminal-title">⚡ FAST CASH EXPRESS SELECTION</div>
                <p style="color: var(--text-white); text-align: center; margin-bottom: 16px;">Select preset amount for instant cash dispensing:</p>
                <div class="menu-grid">
                    <button class="menu-btn" onclick="processFastCash(500)"><span class="icon">💵</span> ₹500</button>
                    <button class="menu-btn" onclick="processFastCash(1000)"><span class="icon">💵</span> ₹1,000</button>
                    <button class="menu-btn" onclick="processFastCash(2000)"><span class="icon">💵</span> ₹2,000</button>
                    <button class="menu-btn" onclick="processFastCash(5000)"><span class="icon">💵</span> ₹5,000</button>
                </div>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 16px auto 0; display: inline-flex;">➔ Return to Main Menu</button>
            `;
            break;

        case "TRANSFER_ACC_INPUT":
            let recipientBtns = "";
            for (let k in accounts) {
                if (accounts[k].accountNumber !== currentAccount.accountNumber) {
                    recipientBtns += `
                        <button class="menu-btn" onclick="selectTransferRecipient('${k}')">
                            <span class="icon">👤</span> ${accounts[k].accountHolder} (${accounts[k].accountNumber})
                        </button>
                    `;
                }
            }
            html = `
                <div class="terminal-title">💸 INTER-BANK FUND TRANSFER</div>
                <p style="color: var(--text-white); text-align: center; margin-bottom: 12px;">Select Beneficiary Account:</p>
                <div class="menu-grid">${recipientBtns}</div>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 16px auto 0; display: inline-flex;">➔ Cancel & Return</button>
            `;
            break;

        case "TRANSFER_AMT_INPUT":
            html = `
                <div class="terminal-title">💸 TRANSFER TO ${transferTargetAccount.accountHolder.toUpperCase()}</div>
                <p style="color: var(--text-white); text-align: center;">Enter amount to transfer to ${transferTargetAccount.accountNumber}:</p>
                <div class="amount-display-box" id="input-buffer-text">₹ 0</div>
                <p style="color: var(--text-dim); text-align: center; font-size: 0.8rem; margin-bottom: 16px;">Press [ENTER] to process transfer.</p>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Cancel</button>
            `;
            break;

        case "STATEMENT_VIEW":
            const last5 = currentAccount.history.slice(-5).reverse();
            let rows = last5.map(t => `
                <tr style="border-bottom: 1px solid rgba(255,255,255,0.1);">
                    <td style="padding: 6px; color: var(--neon-cyan);">${t.id}</td>
                    <td style="padding: 6px; color: #fff;">${t.type}</td>
                    <td style="padding: 6px; color: ${t.type.includes('WITHDRAW') || t.type.includes('SENT') ? '#ff3366' : '#00ff88'}; text-align: right;">₹${t.amount.toLocaleString()}</td>
                    <td style="padding: 6px; color: var(--neon-green); text-align: right;">₹${t.postBalance.toLocaleString()}</td>
                </tr>
            `).join('');

            html = `
                <div class="terminal-title">📜 MINI STATEMENT (LAST 5 TRANSACTIONS)</div>
                <table style="width: 100%; font-size: 0.75rem; border-collapse: collapse; margin-bottom: 16px;">
                    <thead>
                        <tr style="color: var(--neon-yellow); border-bottom: 1px solid var(--neon-cyan);">
                            <th style="text-align: left; padding: 6px;">TXN ID</th>
                            <th style="text-align: left; padding: 6px;">Type</th>
                            <th style="text-align: right; padding: 6px;">Amount</th>
                            <th style="text-align: right; padding: 6px;">Balance</th>
                        </tr>
                    </thead>
                    <tbody>${rows || '<tr><td colspan="4" style="text-align:center; padding:12px;">No transactions yet</td></tr>'}</tbody>
                </table>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Back to Menu</button>
            `;
            break;

        case "HISTORY_VIEW":
            const allTx = currentAccount.history.slice().reverse();
            let allRows = allTx.map(t => `
                <tr style="border-bottom: 1px solid rgba(255,255,255,0.1);">
                    <td style="padding: 4px; color: var(--neon-cyan);">${t.id}</td>
                    <td style="padding: 4px; color: #fff;">${t.timestamp.slice(5, 16)}</td>
                    <td style="padding: 4px; color: #fff;">${t.type}</td>
                    <td style="padding: 4px; color: ${t.type.includes('WITHDRAW') || t.type.includes('SENT') ? '#ff3366' : '#00ff88'}; text-align: right;">₹${t.amount.toLocaleString()}</td>
                </tr>
            `).join('');

            html = `
                <div class="terminal-title">📋 COMPLETE TRANSACTION LOG (${allTx.length} RECORDS)</div>
                <div style="max-height: 220px; overflow-y: auto; margin-bottom: 16px;">
                    <table style="width: 100%; font-size: 0.75rem; border-collapse: collapse;">
                        <thead>
                            <tr style="color: var(--neon-yellow); border-bottom: 1px solid var(--neon-cyan);">
                                <th style="text-align: left; padding: 4px;">ID</th>
                                <th style="text-align: left; padding: 4px;">Time</th>
                                <th style="text-align: left; padding: 4px;">Type</th>
                                <th style="text-align: right; padding: 4px;">Amount</th>
                            </tr>
                        </thead>
                        <tbody>${allRows}</tbody>
                    </table>
                </div>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Back to Menu</button>
            `;
            break;

        case "STATS_VIEW":
            html = `
                <div class="terminal-title">📊 ACCOUNT ANALYTICS & STATS</div>
                <div style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; font-size: 0.85rem; margin-bottom: 16px;">
                    <div style="background: rgba(0,255,136,0.1); padding: 10px; border-radius: 8px; border: 1px solid var(--neon-green);">
                        <span style="color: var(--text-dim); display: block;">Total Deposits</span>
                        <strong style="color: var(--neon-green); font-size: 1.1rem;">₹${(currentAccount.totalDeposits || 0).toLocaleString()}</strong>
                    </div>
                    <div style="background: rgba(255,51,102,0.1); padding: 10px; border-radius: 8px; border: 1px solid var(--neon-red);">
                        <span style="color: var(--text-dim); display: block;">Total Withdrawals</span>
                        <strong style="color: var(--neon-red); font-size: 1.1rem;">₹${(currentAccount.totalWithdrawals || 0).toLocaleString()}</strong>
                    </div>
                    <div style="background: rgba(0,240,255,0.1); padding: 10px; border-radius: 8px; border: 1px solid var(--neon-cyan);">
                        <span style="color: var(--text-dim); display: block;">Highest Deposit</span>
                        <strong style="color: var(--neon-cyan);">₹${(currentAccount.highestDeposit || 0).toLocaleString()}</strong>
                    </div>
                    <div style="background: rgba(255,183,0,0.1); padding: 10px; border-radius: 8px; border: 1px solid var(--neon-yellow);">
                        <span style="color: var(--text-dim); display: block;">Highest Withdrawal</span>
                        <strong style="color: var(--neon-yellow);">₹${(currentAccount.highestWithdrawal || 0).toLocaleString()}</strong>
                    </div>
                </div>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Back to Menu</button>
            `;
            break;

        case "PIN_CHANGE_OLD":
            html = `
                <div class="terminal-title">🔒 CHANGE PIN - STEP 1 OF 3</div>
                <p style="color: var(--text-white); text-align: center;">Enter your Current 4-Digit Security PIN:</p>
                <div class="pin-display-box" id="input-buffer-text">_ _ _ _</div>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Cancel</button>
            `;
            break;

        case "PIN_CHANGE_NEW":
            html = `
                <div class="terminal-title">🔒 CHANGE PIN - STEP 2 OF 3</div>
                <p style="color: var(--text-white); text-align: center;">Enter your NEW 4-Digit Security PIN:</p>
                <div class="pin-display-box" id="input-buffer-text">_ _ _ _</div>
            `;
            break;

        case "PIN_CHANGE_CONFIRM":
            html = `
                <div class="terminal-title">🔒 CHANGE PIN - STEP 3 OF 3</div>
                <p style="color: var(--text-white); text-align: center;">CONFIRM your NEW 4-Digit Security PIN:</p>
                <div class="pin-display-box" id="input-buffer-text">_ _ _ _</div>
            `;
            break;

        case "ACCOUNT_INFO_VIEW":
            html = `
                <div class="terminal-title">📋 ACCOUNT PROFILE INFORMATION</div>
                <div style="font-size: 0.85rem; line-height: 1.8; background: rgba(255,255,255,0.03); padding: 16px; border-radius: 10px; margin-bottom: 16px;">
                    <div>Holder Name   : <strong style="color: var(--neon-yellow);">${currentAccount.accountHolder}</strong></div>
                    <div>Account Number : <strong style="color: var(--neon-cyan);">${currentAccount.accountNumber}</strong></div>
                    <div>Card Number    : <strong style="color: var(--text-white);">****-****-****-${currentAccount.cardNumber.slice(-4)}</strong></div>
                    <div>Account Type   : <span>${currentAccount.accountType}</span></div>
                    <div>Status         : <strong style="color: var(--neon-green);">ACTIVE ✅</strong></div>
                    <div>Daily Limit    : <strong style="color: var(--neon-yellow);">₹${(currentAccount.dailyLimit || 20000).toLocaleString()}</strong></div>
                </div>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Back to Menu</button>
            `;
            break;

        case "VAULT_STATUS_VIEW":
            html = `
                <div class="terminal-title">🏦 ATM HARDWARE & VAULT STATUS</div>
                <div style="font-size: 0.85rem; line-height: 1.8; background: rgba(0,240,255,0.05); border: 1px solid var(--neon-cyan); padding: 16px; border-radius: 10px; margin-bottom: 16px;">
                    <div>Terminal ID    : <strong style="color: var(--neon-cyan);">ATM-NX-9042</strong></div>
                    <div>Location       : <span>Nexus Central Plaza Terminal</span></div>
                    <div>Vault Reserve  : <strong style="color: var(--neon-green);">₹ 500,000.00</strong></div>
                    <div>Hardware Status: <strong style="color: var(--neon-green);">ONLINE & OPERATIONAL ✅</strong></div>
                </div>
                <button class="menu-btn" onclick="setScreen('MAIN_MENU')" style="margin: 0 auto; display: inline-flex;">➔ Back to Menu</button>
            `;
            break;
    }

    sc.innerHTML = html;
    updateDisplayBuffer();
}

function setScreen(sc) {
    currentScreen = sc;
    inputBuffer = "";
    renderScreen();
}

function renderScreenMessage(title, subtitle, callback) {
    const sc = document.getElementById("screen-content");
    sc.innerHTML = `
        <div style="text-align: center; margin: auto 0;">
            <h2 style="color: var(--neon-yellow); font-size: 1.4rem; margin-bottom: 12px;">${title}</h2>
            <p style="color: var(--text-white); font-size: 1rem; margin-bottom: 20px;">${subtitle}</p>
        </div>
    `;
    setTimeout(() => {
        if (callback) callback();
    }, 1800);
}

function showLoadingAnimation(taskName, durationMs, callback) {
    const sc = document.getElementById("screen-content");
    sc.innerHTML = `
        <div class="progress-container">
            <div class="progress-label">⏳ ${taskName}</div>
            <div class="progress-bar-outer">
                <div class="progress-bar-inner" id="inner-bar"></div>
            </div>
        </div>
    `;
    const bar = document.getElementById("inner-bar");
    setTimeout(() => { bar.style.width = "100%"; }, 50);

    setTimeout(() => {
        if (callback) callback();
    }, durationMs);
}
