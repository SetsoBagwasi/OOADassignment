package bank.model;

import java.math.BigDecimal;


 // Implemented by accounts that earn monthly interest (Savings and Investment).//
 
public interface InterestBearing {

    // Interest earned this month on the available  balance, rounded to 2 decimal places//
    BigDecimal calcInterest();

    //Calculates this month interest and credits it to the account//
    void payInterest();

    // The monthly interest rate//
    BigDecimal getInterestRate();
}
