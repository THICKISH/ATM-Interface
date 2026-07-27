package com.bank.atm.service;

import java.util.Random;

/**
 * Provides random banking tips and security awareness guidance for ATM customers.
 */
public class BankingTipProvider {
    private static final String[] TIPS = {
        "💡 Security Tip: Always shield the keypad with your hand while entering your 4-digit PIN.",
        "💡 Security Tip: Never share your PIN, OTP, or CVV with anyone, even bank staff.",
        "💡 Financial Tip: Maintain a emergency buffer of 3-6 months worth of living expenses.",
        "💡 Banking Tip: Check your mini-statement regularly to track unauthorized transactions.",
        "💡 Security Tip: Ensure no stranger is standing too close while using the ATM terminal.",
        "💡 Smart Tip: Set up instant SMS and email alerts for all banking debit transactions.",
        "💡 Financial Tip: Consider splitting your savings into high-yield automated recurring deposits.",
        "💡 Security Tip: Change your ATM PIN every 60-90 days for optimal account security.",
        "💡 Banking Tip: Always wait for the welcome screen to reappear before stepping away from the ATM.",
        "💡 Security Tip: Beware of suspicious devices or loose card slots (skimmers) on the ATM machine."
    };

    private final Random random = new Random();

    public String getRandomTip() {
        return TIPS[random.nextInt(TIPS.length)];
    }
}
