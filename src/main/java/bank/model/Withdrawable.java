package bank.model;

import java.math.BigDecimal;


 //Implemented by accounts that allow withdrawals//

 
public interface Withdrawable {

        // Removes money from the account returns true if the withdrawal went through, false if the balance is too low//
    boolean withdraw(BigDecimal amount);
}
