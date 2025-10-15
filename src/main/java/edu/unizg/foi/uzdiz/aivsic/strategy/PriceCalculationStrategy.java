package edu.unizg.foi.uzdiz.aivsic.strategy;

public interface PriceCalculationStrategy {
    double calculatePrice(
            double basePrice, boolean isWeekend, double weekendDiscount,
            double webDiscount, double trainPenalty
    );
}
