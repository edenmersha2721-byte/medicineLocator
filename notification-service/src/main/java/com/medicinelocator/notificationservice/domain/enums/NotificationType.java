package com.medicinelocator.notificationservice.domain.enums;

/**
 * The full catalogue of events that can produce an in-app notification.
 * Producing services set the type; the frontend can render an icon per type.
 */
public enum NotificationType {

    // ---- Pharmacy admin ----
    REGISTRATION_RECEIVED,      // pharmacy registration submitted, pending approval
    PHARMACY_APPROVED,          // admin approved the pharmacy
    PHARMACY_REJECTED,          // admin rejected the pharmacy (with reason)
    LOW_STOCK,                  // a medicine dropped below the low-stock threshold
    OUT_OF_STOCK,               // a medicine reached zero stock
    MEDICINE_UPDATE_REMINDER,   // nightly reminder to keep medicines up to date

    // ---- Customer ----
    ACCOUNT_WELCOME,            // account verified / welcome
    PRESCRIPTION_PROCESSED,     // uploaded prescription processed, medicines extracted
    PRESCRIPTION_NEEDS_REVIEW,  // prescription could not be read / needs re-upload
    MEDICINE_BACK_IN_STOCK,     // a searched/wishlisted medicine is available again

    // ---- System admin ----
    NEW_PHARMACY_PENDING,       // a new pharmacy registered and awaits approval

    // ---- Fallback ----
    GENERAL
}
