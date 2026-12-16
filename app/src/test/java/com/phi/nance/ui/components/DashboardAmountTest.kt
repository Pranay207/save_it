package com.phi.nance.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class DashboardAmountTest {
    @Test
    fun preservesCentsBeyondFloatPrecision() {
        assertEquals("16,777,216.25", formatDashboardAmount(16_777_216.25, Locale.US))
    }

    @Test
    fun doesNotClampLargeBalancesToALong() {
        assertEquals("100,000,000,000,000,000,000.00", formatDashboardAmount(1e20, Locale.US))
    }

    @Test
    fun followsTheSuppliedDisplayLocale() {
        assertEquals("1.234,50", formatDashboardAmount(1234.5, Locale.GERMANY))
    }

    @Test
    fun showsNegativeNetWithoutLosingItsSign() {
        assertEquals("-125.25", formatDashboardAmount(-125.25, Locale.US))
    }

    @Test
    fun normalizesArithmeticNoiseToCents() {
        assertEquals("0.30", formatDashboardAmount(0.1 + 0.2, Locale.US))
    }

    @Test
    fun doesNotPresentNonFiniteValuesAsARealBalance() {
        for (value in listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
            assertEquals("Unavailable", formatDashboardAmount(value, Locale.US))
        }
    }
}
