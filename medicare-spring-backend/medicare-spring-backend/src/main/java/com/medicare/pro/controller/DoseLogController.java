package com.medicare.pro.controller;

import com.medicare.pro.dto.DoseDtos.*;
import com.medicare.pro.entity.DoseLog;
import com.medicare.pro.security.CurrentUser;
import com.medicare.pro.service.DoseLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/doses")
public class DoseLogController {

    private final DoseLogService doseLogService;
    private final CurrentUser currentUser;

    public DoseLogController(DoseLogService doseLogService, CurrentUser currentUser) {
        this.doseLogService = doseLogService;
        this.currentUser = currentUser;
    }

    @GetMapping("/today")
    public ResponseEntity<TodayScheduleResponse> today() {
        return ResponseEntity.ok(doseLogService.getTodaySchedule(currentUser.getId()));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<DoseLog>> upcoming(@RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(doseLogService.getUpcoming(currentUser.getId(), days));
    }

    @GetMapping("/history")
    public ResponseEntity<HistoryResponse> history(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(doseLogService.getHistory(currentUser.getId(), from, to));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<DoseLog> complete(@PathVariable UUID id) {
        return ResponseEntity.ok(doseLogService.markComplete(id, currentUser.getId()));
    }

    @PatchMapping("/{id}/missed")
    public ResponseEntity<DoseLog> missed(@PathVariable UUID id) {
        return ResponseEntity.ok(doseLogService.markMissed(id, currentUser.getId()));
    }
}
