package com.medicinelocator.salesservice.application.service;

import com.medicinelocator.salesservice.application.dto.response.DailySummaryResponse;
import com.medicinelocator.salesservice.domain.exception.SaleNotFoundException;
import com.medicinelocator.salesservice.domain.model.Sale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Read-only queries over recorded sales: listing, single-sale lookup, per-
 * customer purchase history, and today's summary for the dashboard.
 */
@Service
public class SalesQueryService {

    private final SaleRepository saleRepository;

    public SalesQueryService(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }

    @Transactional(readOnly = true)
    public List<Sale> listSales(UUID pharmacyId) {
        return saleRepository.findByPharmacyId(pharmacyId);
    }

    @Transactional(readOnly = true)
    public Sale getSale(UUID pharmacyId, UUID saleId) {
        return saleRepository.findByIdAndPharmacyId(saleId, pharmacyId)
                .orElseThrow(() -> new SaleNotFoundException(pharmacyId, saleId));
    }

    @Transactional(readOnly = true)
    public List<Sale> customerPurchases(UUID pharmacyId, UUID customerId) {
        return saleRepository.findByCustomer(customerId, pharmacyId);
    }

    @Transactional(readOnly = true)
    public DailySummaryResponse todaySummary(UUID pharmacyId) {
        LocalDate today = LocalDate.now();
        LocalDateTime from = today.atStartOfDay();
        LocalDateTime to = today.atTime(LocalTime.MAX);
        List<Sale> sales = saleRepository.findBetween(pharmacyId, from, to);

        BigDecimal revenue = sales.stream()
                .map(Sale::getTotal)
                .filter(t -> t != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DailySummaryResponse(today, sales.size(), revenue);
    }
}
