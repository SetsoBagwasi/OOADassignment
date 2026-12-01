package bank.controller;

import java.math.BigDecimal;

/** Summary of one monthly interest run: how many accounts were paid and the total paid out. */
public record InterestRunResult(int accountsPaid, BigDecimal totalInterest) {
}
