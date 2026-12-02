package bank.controller;

import java.math.BigDecimal;

// Summary of interest paid//
public record InterestRunResult(int accountsPaid, BigDecimal totalInterest) {
}
