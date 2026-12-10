
package com.wiremit.wiremit_transfers.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FeeCalculator {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.03");
    private static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00");

    private static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("10.00");
    private static final BigDecimal MAXIMUM_AMOUNT = new BigDecimal("1000.00");

    public static BigDecimal calculateFee(BigDecimal amount) {

        // Check that the transfer amount is not null.
        if (amount == null) {
            throw new IllegalArgumentException(
                    "Transfer amount cannot be null"
            );
        }

        // Reject amounts equal to or below $10,
        // and amounts equal to or above $1,000.
        if (amount.compareTo(MINIMUM_AMOUNT) <= 0 ||
                amount.compareTo(MAXIMUM_AMOUNT) >= 0) {

            throw new IllegalArgumentException(
                    "Transfer amount must be greater than 10 and less than 1000"
            );
        }

        // Calculate 3% of the transfer amount
        // and round the result to two decimal places.
        BigDecimal calculatedFee = amount
                .multiply(FEE_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        // Apply the minimum transaction fee of $2.00.
        return calculatedFee.max(MINIMUM_FEE);
    }
}
