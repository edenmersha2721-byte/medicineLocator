package com.medicinelocator.inventory.application.dto.response;

/**
 * Inventory-side dashboard counters: catalogue size and stock/expiry alerts.
 */
public record InventoryStatsResponse(
        long totalMedicines,
        long lowStockCount,
        long expiringSoonCount,
        long expiredCount
) {
}
