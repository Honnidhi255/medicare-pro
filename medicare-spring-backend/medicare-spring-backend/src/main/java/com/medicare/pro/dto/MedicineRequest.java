package com.medicare.pro.dto;

import java.util.List;

public class MedicineRequest {
    public String name;
    public String dosage;
    public String type;
    public String frequency; // "DAILY" | "WEEKLY" | "AS_NEEDED"
    public Integer stockQuantity;
    public Integer lowStockAlert;
    public String notes;
    public String reason;
    public String sideEffects;
    public String startDate; // ISO date string
    public String endDate;   // ISO date string
    public Boolean active;
    public List<String> reminderTimes; // e.g. ["08:00", "20:00"]
}
