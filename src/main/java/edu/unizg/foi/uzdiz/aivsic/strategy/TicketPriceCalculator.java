package edu.unizg.foi.uzdiz.aivsic.strategy;

public class TicketPriceCalculator {
    private PriceCalculationStrategy strategy;

    public TicketPriceCalculator(PriceCalculationStrategy strategy) {
        this.strategy = strategy;
    }

    public double calculatePrice(double basePrice, boolean isWeekend, double weekendDiscount, double webDiscount, double trainPenalty) {
        if (strategy == null) throw new IllegalStateException("GREŠKA: Strategija izračuna cijene ne postoji!");
        return strategy.calculatePrice(basePrice, isWeekend, weekendDiscount, webDiscount, trainPenalty);
    }
}
