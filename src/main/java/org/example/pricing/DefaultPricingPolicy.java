package org.example.pricing;

import org.example.domain.RepairOrder;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class DefaultPricingPolicy implements PricingPolicy {
    private final BigDecimal discountPercentage;
    private final BigDecimal minimumPrice;

    public DefaultPricingPolicy(BigDecimal discountPercentage, BigDecimal minimumPrice) {
        if (discountPercentage == null || discountPercentage.compareTo(BigDecimal.ZERO) < 0 || discountPercentage.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Знижка повинна бути в межах від 0% до 100%.");
        }
        if (minimumPrice == null || minimumPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Мінімальна вартість не може бути від'ємною.");
        }
        this.discountPercentage = discountPercentage;
        this.minimumPrice = minimumPrice;
    }

    @Override
    public BigDecimal calculateCommercialPrice(RepairOrder order) {
        BigDecimal basePrice = order.calculateBaseTotalCost();

        if (basePrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal discountMultiplier = BigDecimal.ONE.subtract(discountPercentage.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        BigDecimal discountedPrice = basePrice.multiply(discountMultiplier).setScale(2, RoundingMode.HALF_UP);

        return discountedPrice.compareTo(minimumPrice) < 0 ? minimumPrice.setScale(2, RoundingMode.HALF_UP) : discountedPrice;
    }
}