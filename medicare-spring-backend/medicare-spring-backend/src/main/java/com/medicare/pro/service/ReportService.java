package com.medicare.pro.service;

import com.medicare.pro.dto.DoseDtos.*;
import com.medicare.pro.entity.DoseLog;
import com.medicare.pro.entity.enums.DoseStatus;
import com.medicare.pro.repository.DoseLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final DoseLogRepository doseLogRepository;

    public ReportService(DoseLogRepository doseLogRepository) {
        this.doseLogRepository = doseLogRepository;
    }

    public ComplianceReportResponse getComplianceTrend(UUID userId, int days) {
        LocalDateTime from = LocalDateTime.now().minusDays(days).with(LocalTime.MIN);
        LocalDateTime to = LocalDateTime.now().with(LocalTime.MAX);

        List<DoseLog> logs = doseLogRepository.findByUserIdAndScheduledForBetweenOrderByScheduledForAsc(userId, from, to);

        // group by day
        Map<String, List<DoseLog>> byDay = logs.stream()
                .collect(Collectors.groupingBy(l -> l.getScheduledFor().toLocalDate().toString(), TreeMap::new, Collectors.toList()));

        List<TrendPoint> trend = new ArrayList<>();
        byDay.forEach((date, dayLogs) -> {
            long total = dayLogs.size();
            long completed = dayLogs.stream().filter(l -> l.getStatus() == DoseStatus.COMPLETED).count();
            int rate = total > 0 ? Math.round((completed * 100f) / total) : 0;
            trend.add(new TrendPoint(date, rate));
        });

        // group by medicine
        Map<String, List<DoseLog>> byMedicine = logs.stream()
                .collect(Collectors.groupingBy(l -> l.getMedicine().getName()));

        List<MedicineBreakdownItem> breakdown = new ArrayList<>();
        byMedicine.forEach((name, medLogs) -> {
            long total = medLogs.size();
            long completed = medLogs.stream().filter(l -> l.getStatus() == DoseStatus.COMPLETED).count();
            int rate = total > 0 ? Math.round((completed * 100f) / total) : 0;
            breakdown.add(new MedicineBreakdownItem(name, rate, total));
        });

        long overallCompleted = logs.stream().filter(l -> l.getStatus() == DoseStatus.COMPLETED).count();
        int overallRate = logs.size() > 0 ? Math.round((overallCompleted * 100f) / logs.size()) : 0;

        return new ComplianceReportResponse(overallRate, trend, breakdown);
    }
}
