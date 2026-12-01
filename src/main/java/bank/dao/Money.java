package bank.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Converts between BigDecimal pula amounts and the whole-thebe integers stored in the database. */
final class Money {

    private Money() {
    }

    /** BWP 12.34 becomes 1234. */
    static long toThebe(BigDecimal pula) {
        return pula.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    /** 1234 becomes BWP 12.34. */
    static BigDecimal fromThebe(long thebe) {
        return BigDecimal.valueOf(thebe, 2);
    }
}
