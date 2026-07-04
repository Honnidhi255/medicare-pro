package com.medicare.pro.controller;

import com.medicare.pro.dto.MedicineRequest;
import com.medicare.pro.dto.MessageResponse;
import com.medicare.pro.entity.Medicine;
import com.medicare.pro.security.CurrentUser;
import com.medicare.pro.service.MedicineService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService medicineService;
    private final CurrentUser currentUser;

    public MedicineController(MedicineService medicineService, CurrentUser currentUser) {
        this.medicineService = medicineService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public ResponseEntity<List<Medicine>> getAll(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(medicineService.getAll(currentUser.getId(), search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medicine> getOne(@PathVariable UUID id) {
        return ResponseEntity.ok(medicineService.getById(id, currentUser.getId()));
    }

    @PostMapping
    public ResponseEntity<Medicine> create(@RequestBody MedicineRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicineService.create(currentUser.getId(), req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicine> update(@PathVariable UUID id, @RequestBody MedicineRequest req) {
        return ResponseEntity.ok(medicineService.update(id, currentUser.getId(), req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable UUID id) {
        medicineService.delete(id, currentUser.getId());
        return ResponseEntity.ok(new MessageResponse("Medicine removed"));
    }
}
