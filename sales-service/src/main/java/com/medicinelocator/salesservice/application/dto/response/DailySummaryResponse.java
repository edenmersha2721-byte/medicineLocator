package com.medicinelocator.salesservice.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Today's sales figures for the dashboard (sales count + revenue).
 */
public record DailySummaryResponse(
        LocalDate date,
        long salesCount,
        BigDecimal totalRevenue
) {
}
