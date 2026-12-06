package org.example.pricing;

import org.example.domain.RepairOrder;
import java.math.BigDecimal;

public interface PricingPolicy {
    BigDecimal calculateCommercialPrice(RepairOrder order);
}