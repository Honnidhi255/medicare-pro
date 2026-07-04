package com.medicare.pro.service;

import com.medicare.pro.dto.DoseDtos.*;
import com.medicare.pro.entity.DoseLog;
import com.medicare.pro.entity.Medicine;
import com.medicare.pro.entity.ReminderTime;
import com.medicare.pro.entity.enums.DoseStatus;
import com.medicare.pro.exception.ApiException;
import com.medicare.pro.repository.DoseLogRepository;
import com.medicare.pro.repository.MedicineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class DoseLogService {

    private final DoseLogRepository doseLogRepository;
    private final MedicineRepository medicineRepository;

    public DoseLogService(DoseLogRepository doseLogRepository, MedicineRepository medicineRepository) {
        this.doseLogRepository = doseLogRepository;
        this.medicineRepository = medicineRepository;
    }

    public TodayScheduleResponse getTodaySchedule(UUID userId) {
        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.now().with(LocalTime.MAX);

        List<DoseLog> logs = doseLogRepository.findByUserIdAndScheduledForBetweenOrderByScheduledForAsc(userId, startOfDay, endOfDay);

        long completed = logs.stream().filter(l -> l.getStatus() == DoseStatus.COMPLETED).count();
        long pending = logs.stream().filter(l -> l.getStatus() == DoseStatus.PENDING).count();
        long missed = logs.stream().filter(l -> l.getStatus() == DoseStatus.MISSED).count();

        DoseStats stats = new DoseStats(logs.size(), completed, pending, missed);
        return new TodayScheduleResponse(stats, logs);
    }

    public List<DoseLog> getUpcoming(UUID userId, int days) {
        LocalDateTime from = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime to = LocalDateTime.now().plusDays(days).with(LocalTime.MAX);
        return doseLogRepository.findByUserIdAndScheduledForBetweenOrderByScheduledForAsc(userId, from, to);
    }

    public HistoryResponse getHistory(UUID userId, LocalDateTime from, LocalDateTime to) {
        List<DoseLog> logs;
        if (from != null || to != null) {
            LocalDateTime effectiveFrom = from != null ? from : LocalDateTime.now().minusYears(5);
            LocalDateTime effectiveTo = to != null ? to : LocalDateTime.now();
            logs = doseLogRepository.findByUserIdAndScheduledForBetweenOrderByScheduledForDesc(userId, effectiveFrom, effectiveTo);
        } else {
            logs = doseLogRepository.findByUserIdOrderByScheduledForDesc(userId);
        }

        long total = logs.size();
        long completed = logs.stream().filter(l -> l.getStatus() == DoseStatus.COMPLETED).count();
        long missed = logs.stream().filter(l -> l.getStatus() == DoseStatus.MISSED).count();
        int complianceRate = total > 0 ? Math.round((completed * 100f) / total) : 0;

        return new HistoryResponse(complianceRate, total, completed, missed, logs);
    }

    public DoseLog markComplete(UUID id, UUID userId) {
        DoseLog log = doseLogRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Dose log not found"));

        log.setStatus(DoseStatus.COMPLETED);
        log.setTakenAt(LocalDateTime.now());
        doseLogRepository.save(log);

        Medicine medicine = log.getMedicine();
        medicine.setStockQuantity(Math.max(0, medicine.getStockQuantity() - 1));
        medicineRepository.save(medicine);

        return log;
    }

    public DoseLog markMissed(UUID id, UUID userId) {
        DoseLog log = doseLogRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Dose log not found"));

        log.setStatus(DoseStatus.MISSED);
        doseLogRepository.save(log);
        return log;
    }

    /**
     * Generates today's DoseLog rows from every active medicine's reminder times.
     * Called once at startup and once daily by the scheduler - mirrors the Node
     * version's node-cron job. Safe to re-run: skips any dose log that already
     * exists for the exact same medicine + time.
     */
    public int generateTodayDoseLogs() {
        List<Medicine> medicines = medicineRepository.findByActiveTrue();
        int created = 0;

        for (Medicine medicine : medicines) {
            for (ReminderTime rt : medicine.getReminderTimes()) {
                String[] parts = rt.getTime().split(":");
                int hour = Integer.parseInt(parts[0]);
                int minute = Integer.parseInt(parts[1]);

                LocalDateTime scheduledFor = LocalDateTime.now()
                        .withHour(hour).withMinute(minute).withSecond(0).withNano(0);

                boolean exists = doseLogRepository.findByMedicineIdAndScheduledFor(medicine.getId(), scheduledFor).isPresent();
                if (exists) continue;

                DoseLog log = new DoseLog();
                log.setUser(medicine.getUser());
                log.setMedicine(medicine);
                log.setScheduledFor(scheduledFor);
                log.setStatus(DoseStatus.PENDING);
                doseLogRepository.save(log);
                created++;
            }
        }
        return created;
    }
}
