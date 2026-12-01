package bank.model;

import java.math.BigDecimal;


 //Implemented by accounts that allow withdrawals//

 
public interface Withdrawable {

    
     // Removes money from the account @return true if the withdrawal went through, false if the balance is too low//
     @throws IllegalArgumentException 
     
    boolean withdraw(BigDecimal amount);
}
