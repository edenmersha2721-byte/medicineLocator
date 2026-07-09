package com.medicinelocator.auth.domain.enums;

public enum Role {
    CUSTOMER,
    PHARMACY,
    ADMIN,          // super admin — full control
    REPORT_ADMIN    // sub-admin — report/moderation only
}