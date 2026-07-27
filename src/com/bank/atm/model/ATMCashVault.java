package com.bank.atm.model;

/**
 * Simulates physical ATM cash hardware and available cash reserve.
 * Prevents dispensing more physical cash than available inside the machine vault.
 */
public class ATMCashVault {
    private double availableCash;
    private final String atmId;
    private final String location;

    public ATMCashVault(String atmId, String location, double initialCash) {
        this.atmId = atmId;
        this.location = location;
        this.availableCash = initialCash;
    }

    public boolean hasEnoughCash(double amount) {
        return availableCash >= amount;
    }

    public synchronized void dispenseCash(double amount) {
        if (!hasEnoughCash(amount)) {
            throw new IllegalStateException("ATM temporary out of cash or physical cash vault limit reached.");
        }
        availableCash -= amount;
    }

    public synchronized void addCash(double amount) {
        availableCash += amount;
    }

    public double getAvailableCash() {
        return availableCash;
    }

    public String getAtmId() {
        return atmId;
    }

    public String getLocation() {
        return location;
    }

    public String toFileFormat() {
        return String.join("|", atmId, location, String.valueOf(availableCash));
    }

    public static ATMCashVault fromFileFormat(String line) {
        String[] parts = line.split("\\|");
        if (parts.length >= 3) {
            return new ATMCashVault(parts[0], parts[1], Double.parseDouble(parts[2]));
        }
        return new ATMCashVault("ATM-NX-9042", "Nexus Central Plaza", 500000.0);
    }
}
