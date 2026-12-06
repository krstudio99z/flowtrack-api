package com.krs.flowtrack.flowtrack_api.dto;

import java.math.BigDecimal;

public record SavingsRateComparison(
        BigDecimal currentPercentage,
        BigDecimal previousPercentage,
        BigDecimal changePercentagePoints
) {
}
