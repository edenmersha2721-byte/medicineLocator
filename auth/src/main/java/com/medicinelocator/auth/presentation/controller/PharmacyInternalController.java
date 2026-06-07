package com.medicinelocator.auth.presentation.controller;

import com.medicinelocator.auth.application.dto.response.PharmacyProfileResponse;
import com.medicinelocator.auth.application.query.GetPharmacyProfileQuery;
import com.medicinelocator.auth.application.query.handler.GetPharmacyProfileHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Internal REST endpoint consumed by the Inventory Service.
 *
 * Route: GET /internal/pharmacies/{pharmacyId}
 *
 * This endpoint is NOT exposed through the public API Gateway.
 * It is a service-to-service endpoint only.
 * In production, restrict access to this path at the network/gateway level.
 */
@RestController
@RequestMapping("/internal/pharmacies")
public class PharmacyInternalController {

    private static final Logger log = LoggerFactory.getLogger(PharmacyInternalController.class);

    private final GetPharmacyProfileHandler getPharmacyProfileHandler;

    public PharmacyInternalController(GetPharmacyProfileHandler getPharmacyProfileHandler) {
        this.getPharmacyProfileHandler = getPharmacyProfileHandler;
    }

    /**
     * GET /internal/pharmacies/{pharmacyId}
     *
     * Returns the pharmacy's profile data needed by the Inventory Service
     * to enrich medicine records before sending them to the Search Service.
     */
    @GetMapping("/{pharmacyId}")
    public ResponseEntity<PharmacyProfileResponse> getPharmacyProfile(
            @PathVariable UUID pharmacyId) {
        log.debug("Internal pharmacy profile request: pharmacyId={}", pharmacyId);
        PharmacyProfileResponse response = getPharmacyProfileHandler.handle(
                new GetPharmacyProfileQuery(pharmacyId));
        return ResponseEntity.ok(response);
    }
}