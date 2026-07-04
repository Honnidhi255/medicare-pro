package com.medicare.pro.dto;

import com.medicare.pro.entity.DoseLog;
import java.util.List;

public class DoseDtos {

    public static class DoseStats {
        public long total;
        public long completed;
        public long pending;
        public long missed;

        public DoseStats(long total, long completed, long pending, long missed) {
            this.total = total;
            this.completed = completed;
            this.pending = pending;
            this.missed = missed;
        }
    }

    public static class TodayScheduleResponse {
        public DoseStats stats;
        public List<DoseLog> logs;

        public TodayScheduleResponse(DoseStats stats, List<DoseLog> logs) {
            this.stats = stats;
            this.logs = logs;
        }
    }

    public static class HistoryResponse {
        public int complianceRate;
        public long totalDoses;
        public long completedDoses;
        public long missedDoses;
        public List<DoseLog> logs;

        public HistoryResponse(int complianceRate, long totalDoses, long completedDoses, long missedDoses, List<DoseLog> logs) {
            this.complianceRate = complianceRate;
            this.totalDoses = totalDoses;
            this.completedDoses = completedDoses;
            this.missedDoses = missedDoses;
            this.logs = logs;
        }
    }

    public static class TrendPoint {
        public String date;
        public int complianceRate;

        public TrendPoint(String date, int complianceRate) {
            this.date = date;
            this.complianceRate = complianceRate;
        }
    }

    public static class MedicineBreakdownItem {
        public String name;
        public int complianceRate;
        public long totalDoses;

        public MedicineBreakdownItem(String name, int complianceRate, long totalDoses) {
            this.name = name;
            this.complianceRate = complianceRate;
            this.totalDoses = totalDoses;
        }
    }

    public static class ComplianceReportResponse {
        public int overallRate;
        public List<TrendPoint> trend;
        public List<MedicineBreakdownItem> medicineBreakdown;

        public ComplianceReportResponse(int overallRate, List<TrendPoint> trend, List<MedicineBreakdownItem> medicineBreakdown) {
            this.overallRate = overallRate;
            this.trend = trend;
            this.medicineBreakdown = medicineBreakdown;
        }
    }
}
