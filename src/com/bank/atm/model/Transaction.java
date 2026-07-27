package com.bank.atm.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents an individual financial transaction performed on the ATM system.
 * Includes auto-generated unique ID, timestamp, transaction type, amount,
 * post-transaction balance, and execution status.
 */
public class Transaction {
    private final String transactionId;
    private final String timestamp;
    private final String type;
    private final double amount;
    private final double postBalance;
    private final String description;
    private final String status;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(String type, double amount, double postBalance, String description, String status) {
        this.transactionId = generateTransactionId();
        this.timestamp = LocalDateTime.now().format(FORMATTER);
        this.type = type;
        this.amount = amount;
        this.postBalance = postBalance;
        this.description = description;
        this.status = status;
    }

    public Transaction(String transactionId, String timestamp, String type, double amount, double postBalance, String description, String status) {
        this.transactionId = transactionId;
        this.timestamp = timestamp;
        this.type = type;
        this.amount = amount;
        this.postBalance = postBalance;
        this.description = description;
        this.status = status;
    }

    private String generateTransactionId() {
        long randomNum = 1000000000L + (long) (Math.random() * 9000000000L);
        return "TXN-" + randomNum;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getPostBalance() {
        return postBalance;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    /**
     * Converts transaction data into a pipe-delimited format for file persistence.
     */
    public String toFileFormat() {
        return String.join("|", transactionId, timestamp, type, String.valueOf(amount), String.valueOf(postBalance), description, status);
    }

    /**
     * Parses a pipe-delimited transaction line from file storage.
     */
    public static Transaction fromFileFormat(String line) {
        String[] parts = line.split("\\|");
        if (parts.length >= 7) {
            return new Transaction(
                parts[0],
                parts[1],
                parts[2],
                Double.parseDouble(parts[3]),
                Double.parseDouble(parts[4]),
                parts[5],
                parts[6]
            );
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %-14s | ₹%,10.2f | ₹%,12.2f | %s",
                transactionId, timestamp, type, amount, postBalance, status);
    }
}
