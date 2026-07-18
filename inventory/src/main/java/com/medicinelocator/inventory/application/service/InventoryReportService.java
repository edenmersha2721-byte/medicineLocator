package com.medicinelocator.inventory.application.service;

import com.medicinelocator.inventory.application.dto.response.InventoryStatsResponse;
import com.medicinelocator.inventory.domain.model.Medicine;
import com.medicinelocator.inventory.domain.model.MedicineBatch;
import com.medicinelocator.inventory.domain.model.StockMovement;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Read-only inventory reporting: stock-movement history, per-medicine batches,
 * low-stock, and expiry (soon / already expired). All queries are scoped to the
 * owning pharmacy.
 */
@Service
public class InventoryReportService {

    private final MedicineService medicineService;
    private final MedicineBatchRepository batchRepository;
    private final StockMovementRepository stockMovementRepository;
    private final int expiryWarningDays;

    public InventoryReportService(MedicineService medicineService,
                                  MedicineBatchRepository batchRepository,
                                  StockMovementRepository stockMovementRepository,
                                  @Value("${inventory.expiry-warning-days:30}") int expiryWarningDays) {
        this.medicineService = medicineService;
        this.batchRepository = batchRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.expiryWarningDays = expiryWarningDays;
    }

    @Transactional(readOnly = true)
    public List<StockMovement> stockMovements(UUID pharmacyId, UUID medicineId) {
        return stockMovementRepository.findByMedicineIdAndPharmacyId(medicineId, pharmacyId);
    }

    @Transactional(readOnly = true)
    public List<MedicineBatch> batches(UUID medicineId) {
        return batchRepository.findByMedicineIdFefo(medicineId);
    }

    @Transactional(readOnly = true)
    public List<Medicine> lowStock(UUID pharmacyId) {
        return medicineService.findLowStock(pharmacyId);
    }

    /** Batches expiring within {@code withinDays} days from today (inclusive). */
    @Transactional(readOnly = true)
    public List<MedicineBatch> expiringSoon(UUID pharmacyId, int withinDays) {
        LocalDate today = LocalDate.now();
        return batchRepository.findExpiringBetween(pharmacyId, today, today.plusDays(withinDays));
    }

    /** Batches whose expiry date is already in the past. */
    @Transactional(readOnly = true)
    public List<MedicineBatch> expired(UUID pharmacyId) {
        return batchRepository.findExpired(pharmacyId, LocalDate.now());
    }

    /** Dashboard counters for a pharmacy: catalogue size + stock/expiry alerts. */
    @Transactional(readOnly = true)
    public InventoryStatsResponse stats(UUID pharmacyId) {
        LocalDate today = LocalDate.now();
        long total = medicineService.countActiveMedicines(pharmacyId);
        long lowStock = medicineService.findLowStock(pharmacyId).size();
        long expiringSoon = batchRepository
                .findExpiringBetween(pharmacyId, today, today.plusDays(expiryWarningDays)).size();
        long expired = batchRepository.findExpired(pharmacyId, today).size();
        return new InventoryStatsResponse(total, lowStock, expiringSoon, expired);
    }
}
