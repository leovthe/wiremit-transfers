package com.wiremit.wiremit_transfers.service;

import java.math.BigDecimal;
import org.junit.jupiter.api
        .Test;
import static org.junit.jupiter.api.Assertions.*;

public class FeeCalculatorTest {

    @Test
    void shouldApplyMinimumFeeForSmallTransfers() {
        BigDecimal fee = FeeCalculator.calculateFee(
                new BigDecimal("50.00")
        );

        assertEquals(new BigDecimal("2.00"), fee);
    }

    @Test
    void shouldCalculateThreePercentForLargerTransfers() {
        BigDecimal fee = FeeCalculator.calculateFee(
                new BigDecimal("100.00")
        );

        assertEquals(new BigDecimal("3.00"), fee);
    }

    @Test
    void shouldCalculateFeeAtMaximumTransferAmount() {
        BigDecimal fee = FeeCalculator.calculateFee(
                new BigDecimal("1000.00")
        );

        assertEquals(new BigDecimal("30.00"), fee);
    }

    @Test
    void shouldRoundFeeToTwoDecimalPlaces() {
        BigDecimal fee = FeeCalculator.calculateFee(
                new BigDecimal("66.67")
        );

        assertEquals(new BigDecimal("2.00"), fee);
    }

    @Test
    void shouldRejectAmountBelowMinimum() {
        assertThrows(IllegalArgumentException.class, () ->
                FeeCalculator.calculateFee(new BigDecimal("9.99"))
        );
    }

    @Test
    void shouldRejectAmountAboveMaximum() {
        assertThrows(IllegalArgumentException.class, () ->
                FeeCalculator.calculateFee(new BigDecimal("1000.01"))
        );
    }

    @Test
    void shouldRejectNullAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                FeeCalculator.calculateFee(null)
        );
    }
}
