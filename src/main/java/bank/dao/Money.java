package bank.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Converts money stored in the database.//
final class Money {

    private Money() {
    }

    
    static long toThebe(BigDecimal pula) {
        return pula.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    
    static BigDecimal fromThebe(long thebe) {
        return BigDecimal.valueOf(thebe, 2);
    }
}
