package com.medicare.pro.repository;

import com.medicare.pro.entity.DoseLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoseLogRepository extends JpaRepository<DoseLog, UUID> {

    List<DoseLog> findByUserIdAndScheduledForBetweenOrderByScheduledForAsc(
            UUID userId, LocalDateTime from, LocalDateTime to);

    List<DoseLog> findByUserIdAndScheduledForBetweenOrderByScheduledForDesc(
            UUID userId, LocalDateTime from, LocalDateTime to);

    List<DoseLog> findByUserIdOrderByScheduledForDesc(UUID userId);

    Optional<DoseLog> findByIdAndUserId(UUID id, UUID userId);

    Optional<DoseLog> findByMedicineIdAndScheduledFor(UUID medicineId, LocalDateTime scheduledFor);
}
