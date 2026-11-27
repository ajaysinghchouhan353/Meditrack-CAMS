package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.entity.Bill;
import java.io.Serializable;

/**
 * Strategy interface for different billing strategies.
 * Demonstrates Strategy design pattern for flexible billing calculations.
 */
public interface BillingStrategy extends Serializable {
    /**
     * Calculate the total bill amount based on strategy.
     * @param bill the bill to calculate
     * @return the calculated amount
     */
    double calculateAmount(Bill bill);

    default double generateBill(Bill bill) {
        return calculateAmount(bill);
    }

    /**
     * Get strategy name.
     * @return strategy name
     */
    String getStrategyName();
}
