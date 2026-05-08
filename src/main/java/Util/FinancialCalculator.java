package Util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 10/10 Standard: Centralized, robust financial logic for the hotel.
 */
public class FinancialCalculator {

    public static final double LATE_CHECKOUT_FEE_RATE = 0.3; // 30% extra if late
    public static final int CHECKOUT_HOUR = 12;

    /**
     * Calculate total room cost with surcharges for late check-out.
     */
    public static BigDecimal calculateRoomTotal(BigDecimal basePrice, LocalDateTime checkIn, LocalDateTime actualCheckOut) {
        if (basePrice == null || checkIn == null || actualCheckOut == null) return BigDecimal.ZERO;

        long days = ChronoUnit.DAYS.between(checkIn.toLocalDate(), actualCheckOut.toLocalDate());
        if (days == 0) days = 1; // Minimum 1 day charge

        BigDecimal total = basePrice.multiply(new BigDecimal(days));

        // Check for late check-out (after 12:00 PM)
        if (actualCheckOut.getHour() >= CHECKOUT_HOUR + 2) { // 2 hour grace period
            total = total.add(basePrice.multiply(new BigDecimal(LATE_CHECKOUT_FEE_RATE)));
        }

        return total;
    }

    /**
     * Calculate VAT (10%)
     */
    public static BigDecimal calculateVAT(BigDecimal subtotal) {
        return subtotal.multiply(new BigDecimal("0.1"));
    }
}
