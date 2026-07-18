package com.medicinelocator.salesservice.application.service;

import com.medicinelocator.salesservice.application.dto.response.DailySummaryResponse;
import com.medicinelocator.salesservice.application.dto.response.SalesAnalyticsResponse;
import com.medicinelocator.salesservice.application.dto.response.TopMedicineResponse;
import com.medicinelocator.salesservice.domain.exception.SaleNotFoundException;
import com.medicinelocator.salesservice.domain.model.Sale;
import com.medicinelocator.salesservice.domain.model.SaleItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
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

    /**
     * Revenue, profit (sell - buy) and sale count over an inclusive date range.
     */
    @Transactional(readOnly = true)
    public SalesAnalyticsResponse analytics(UUID pharmacyId, LocalDate from, LocalDate to) {
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(LocalTime.MAX);

        long salesCount = saleRepository.findBetween(pharmacyId, start, end).size();
        List<SaleItem> items = saleRepository.findItemsBetween(pharmacyId, start, end);

        BigDecimal revenue = items.stream()
                .map(SaleItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal profit = items.stream()
                .map(SaleItem::lineProfit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SalesAnalyticsResponse(from, to, salesCount, revenue, profit);
    }

    /**
     * Best-selling medicines over a date range, ranked by units sold.
     */
    @Transactional(readOnly = true)
    public List<TopMedicineResponse> topMedicines(UUID pharmacyId, LocalDate from, LocalDate to, int limit) {
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(LocalTime.MAX);
        List<SaleItem> items = saleRepository.findItemsBetween(pharmacyId, start, end);

        record Agg(String name, long qty, BigDecimal revenue) {}
        java.util.Map<UUID, Agg> byMedicine = new java.util.HashMap<>();
        for (SaleItem item : items) {
            byMedicine.merge(item.getMedicineId(),
                    new Agg(item.getMedicineName(), item.getQuantity(), item.lineTotal()),
                    (a, b) -> new Agg(a.name() != null ? a.name() : b.name(),
                            a.qty() + b.qty(), a.revenue().add(b.revenue())));
        }

        return byMedicine.entrySet().stream()
                .map(e -> new TopMedicineResponse(
                        e.getKey(), e.getValue().name(), e.getValue().qty(), e.getValue().revenue()))
                .sorted(Comparator.comparingLong(TopMedicineResponse::quantitySold).reversed())
                .limit(limit)
                .toList();
    }
}
