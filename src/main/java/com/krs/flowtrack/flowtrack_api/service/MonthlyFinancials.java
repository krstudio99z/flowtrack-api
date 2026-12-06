package com.krs.flowtrack.flowtrack_api.service;

import java.math.BigDecimal;

record MonthlyFinancials(
        BigDecimal earnedIncome,
        BigDecimal expenses,
        BigDecimal workHours,
        BigDecimal savingsRate
) {
}
