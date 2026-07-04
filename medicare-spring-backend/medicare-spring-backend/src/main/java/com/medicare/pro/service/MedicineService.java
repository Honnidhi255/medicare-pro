package com.medicare.pro.service;

import com.medicare.pro.dto.MedicineRequest;
import com.medicare.pro.entity.Medicine;
import com.medicare.pro.entity.ReminderTime;
import com.medicare.pro.entity.User;
import com.medicare.pro.entity.enums.Frequency;
import com.medicare.pro.exception.ApiException;
import com.medicare.pro.repository.MedicineRepository;
import com.medicare.pro.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    public MedicineService(MedicineRepository medicineRepository, UserRepository userRepository) {
        this.medicineRepository = medicineRepository;
        this.userRepository = userRepository;
    }

    public List<Medicine> getAll(UUID userId, String search) {
        if (search != null && !search.isBlank()) {
            return medicineRepository.findByUserIdAndActiveTrueAndNameContainingIgnoreCaseOrderByCreatedAtDesc(userId, search);
        }
        return medicineRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(userId);
    }

    public Medicine getById(UUID id, UUID userId) {
        return medicineRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Medicine not found"));
    }

    public Medicine create(UUID userId, MedicineRequest req) {
        if (isBlank(req.name) || isBlank(req.dosage) || isBlank(req.type)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "name, dosage, and type are required");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        Medicine medicine = new Medicine();
        medicine.setUser(user);
        medicine.setName(req.name);
        medicine.setDosage(req.dosage);
        medicine.setType(req.type);
        medicine.setFrequency(parseFrequency(req.frequency));
        medicine.setStockQuantity(req.stockQuantity != null ? req.stockQuantity : 0);
        medicine.setLowStockAlert(req.lowStockAlert != null ? req.lowStockAlert : 5);
        medicine.setNotes(req.notes);
        medicine.setReason(req.reason);
        medicine.setSideEffects(req.sideEffects);
        medicine.setStartDate(req.startDate != null ? parseDate(req.startDate) : LocalDateTime.now());
        medicine.setEndDate(req.endDate != null && !req.endDate.isBlank() ? parseDate(req.endDate) : null);

        attachReminderTimes(medicine, req.reminderTimes);

        return medicineRepository.save(medicine);
    }

    public Medicine update(UUID id, UUID userId, MedicineRequest req) {
        Medicine medicine = getById(id, userId);

        if (req.name != null) medicine.setName(req.name);
        if (req.dosage != null) medicine.setDosage(req.dosage);
        if (req.type != null) medicine.setType(req.type);
        if (req.frequency != null) medicine.setFrequency(parseFrequency(req.frequency));
        if (req.stockQuantity != null) medicine.setStockQuantity(req.stockQuantity);
        if (req.lowStockAlert != null) medicine.setLowStockAlert(req.lowStockAlert);
        if (req.notes != null) medicine.setNotes(req.notes);
        if (req.reason != null) medicine.setReason(req.reason);
        if (req.sideEffects != null) medicine.setSideEffects(req.sideEffects);
        if (req.endDate != null) medicine.setEndDate(req.endDate.isBlank() ? null : parseDate(req.endDate));
        if (req.active != null) medicine.setActive(req.active);

        if (req.reminderTimes != null) {
            medicine.getReminderTimes().clear();
            attachReminderTimes(medicine, req.reminderTimes);
        }

        return medicineRepository.save(medicine);
    }

    public void delete(UUID id, UUID userId) {
        Medicine medicine = getById(id, userId);
        medicine.setActive(false); // soft delete, keeps dose history intact
        medicineRepository.save(medicine);
    }

    // ----- helpers -----

    private void attachReminderTimes(Medicine medicine, List<String> times) {
        if (times == null) return;
        for (String t : times) {
            ReminderTime rt = new ReminderTime();
            rt.setMedicine(medicine);
            rt.setTime(t);
            medicine.getReminderTimes().add(rt);
        }
    }

    private Frequency parseFrequency(String value) {
        if (value == null) return Frequency.DAILY;
        try {
            return Frequency.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Frequency.DAILY;
        }
    }

    private LocalDateTime parseDate(String isoDate) {
        // accepts "yyyy-MM-dd" (from <input type="date">) or a full ISO datetime
        if (isoDate.length() == 10) {
            return LocalDate.parse(isoDate).atStartOfDay();
        }
        return LocalDateTime.parse(isoDate);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
