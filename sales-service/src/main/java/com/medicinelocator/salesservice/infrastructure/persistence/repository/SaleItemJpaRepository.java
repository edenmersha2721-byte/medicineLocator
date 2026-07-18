package com.medicinelocator.salesservice.infrastructure.persistence.repository;

import com.medicinelocator.salesservice.infrastructure.persistence.entity.SaleItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SaleItemJpaRepository extends JpaRepository<SaleItemEntity, UUID> {

    List<SaleItemEntity> findBySaleId(UUID saleId);
}
