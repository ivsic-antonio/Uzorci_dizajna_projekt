package edu.unizg.foi.uzdiz.aivsic.strategy;

public class PriceCalculationRegister implements PriceCalculationStrategy {
    @Override
    public double calculatePrice(double basePrice, boolean isWeekend, double weekendDiscount, double webDiscount, double trainPenalty) {
        double price = basePrice;

        if (isWeekend) {
            price = price * (1 - weekendDiscount / 100);
        }

        return price;
    }
}
