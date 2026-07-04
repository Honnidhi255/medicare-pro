package com.medicare.pro.repository;

import com.medicare.pro.entity.ReminderTime;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ReminderTimeRepository extends JpaRepository<ReminderTime, UUID> {
    List<ReminderTime> findByMedicineId(UUID medicineId);
    void deleteByMedicineId(UUID medicineId);
}
