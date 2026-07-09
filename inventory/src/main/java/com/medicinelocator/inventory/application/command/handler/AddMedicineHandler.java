package com.medicinelocator.inventory.application.command.handler;

import com.medicinelocator.inventory.application.command.AddMedicineCommand;
import com.medicinelocator.inventory.application.dto.response.PharmacyProfileResponse;
import com.medicinelocator.inventory.application.service.MedicineService;
import com.medicinelocator.inventory.application.service.PharmacyProfileService;
import com.medicinelocator.inventory.application.service.SearchIndexClient;
import com.medicinelocator.inventory.application.service.StockNotificationPublisher;
import com.medicinelocator.inventory.domain.exception.DuplicateMedicineException;
import com.medicinelocator.inventory.domain.model.Medicine;
import com.medicinelocator.inventory.infrastructure.redis.InventoryCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class AddMedicineHandler {

    private static final Logger log = LoggerFactory.getLogger(AddMedicineHandler.class);

    private final MedicineService medicineService;
    private final PharmacyProfileService pharmacyProfileService;
    private final SearchIndexClient searchIndexClient;
    private final InventoryCacheService cacheService;
    private final StockNotificationPublisher stockNotificationPublisher;

    public AddMedicineHandler(MedicineService medicineService,
                              PharmacyProfileService pharmacyProfileService,
                              SearchIndexClient searchIndexClient,
                              InventoryCacheService cacheService,
                              StockNotificationPublisher stockNotificationPublisher) {
        this.medicineService = medicineService;
        this.pharmacyProfileService = pharmacyProfileService;
        this.searchIndexClient = searchIndexClient;
        this.cacheService = cacheService;
        this.stockNotificationPublisher = stockNotificationPublisher;
    }

    @Transactional
    public Medicine handle(AddMedicineCommand command) {
        if (medicineService.existsByPharmacyIdAndMedicineName(
                command.getPharmacyId(), command.getMedicineName())) {
            throw new DuplicateMedicineException(
                    "Medicine '" + command.getMedicineName()
                            + "' already exists in your inventory");
        }

        boolean available = command.getStockQuantity() > 0;

        Medicine medicine = new Medicine(
                UUID.randomUUID(),
                command.getPharmacyId(),
                command.getMedicineName(),
                command.getGenericName(),
                command.getBrandName(),
                command.getCategory(),
                command.getDescription(),
                command.getPrice(),
                command.getStockQuantity(),
                available,
                command.isRequiresPrescription(),
                command.getExpiryDate(),
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        Medicine saved = medicineService.save(medicine);
        cacheService.evictPharmacyInventoryCache(command.getPharmacyId());

        pushToSearchIndex(saved);
        stockNotificationPublisher.onMedicineAdded(saved, saved.getStockQuantity());

        log.info("Medicine added: id={} pharmacyId={} name={}",
                saved.getId(), saved.getPharmacyId(), saved.getMedicineName());
        return saved;
    }

    private void pushToSearchIndex(Medicine medicine) {
        try {
            PharmacyProfileResponse profile = pharmacyProfileService
                    .findById(medicine.getPharmacyId())
                    .orElseThrow(() -> new RuntimeException(
                            "Pharmacy not found in Auth Service for id: "
                                    + medicine.getPharmacyId()));

            searchIndexClient.indexMedicine(
                    medicine,
                    profile.getPharmacyName(),
                    profile.getAddress(),
                    profile.getCity(),
                    profile.getLatitude(),
                    profile.getLongitude(),
                    profile.isOpen()
            );

            log.info("Search index push successful: medicineId={} pharmacyId={}",
                    medicine.getId(), medicine.getPharmacyId());

        } catch (Exception e) {
            log.error("Failed to push medicine to search index: medicineId={} pharmacyId={} error={}",
                    medicine.getId(), medicine.getPharmacyId(), e.getMessage(), e);
        }
    }
}