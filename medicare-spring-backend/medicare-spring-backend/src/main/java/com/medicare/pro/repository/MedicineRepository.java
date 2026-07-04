package com.medicare.pro.repository;

import com.medicare.pro.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicineRepository extends JpaRepository<Medicine, UUID> {
    List<Medicine> findByUserIdAndActiveTrueOrderByCreatedAtDesc(UUID userId);
    List<Medicine> findByUserIdAndActiveTrueAndNameContainingIgnoreCaseOrderByCreatedAtDesc(UUID userId, String name);
    Optional<Medicine> findByIdAndUserId(UUID id, UUID userId);
    List<Medicine> findByActiveTrue();
}
