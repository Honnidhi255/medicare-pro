package com.medicare.pro.controller;

import com.medicare.pro.dto.HealthProfileRequest;
import com.medicare.pro.entity.HealthProfile;
import com.medicare.pro.security.CurrentUser;
import com.medicare.pro.service.HealthProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final HealthProfileService healthProfileService;
    private final CurrentUser currentUser;

    public ProfileController(HealthProfileService healthProfileService, CurrentUser currentUser) {
        this.healthProfileService = healthProfileService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public ResponseEntity<HealthProfile> get() {
        return ResponseEntity.ok(healthProfileService.get(currentUser.getId()));
    }

    @PutMapping
    public ResponseEntity<HealthProfile> upsert(@RequestBody HealthProfileRequest req) {
        return ResponseEntity.ok(healthProfileService.upsert(currentUser.getId(), req));
    }
}
