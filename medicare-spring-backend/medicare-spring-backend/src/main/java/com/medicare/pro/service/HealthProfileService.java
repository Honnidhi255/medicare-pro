package com.medicare.pro.service;

import com.medicare.pro.dto.HealthProfileRequest;
import com.medicare.pro.entity.HealthProfile;
import com.medicare.pro.entity.User;
import com.medicare.pro.exception.ApiException;
import com.medicare.pro.repository.HealthProfileRepository;
import com.medicare.pro.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class HealthProfileService {

    private final HealthProfileRepository healthProfileRepository;
    private final UserRepository userRepository;

    public HealthProfileService(HealthProfileRepository healthProfileRepository, UserRepository userRepository) {
        this.healthProfileRepository = healthProfileRepository;
        this.userRepository = userRepository;
    }

    public HealthProfile get(UUID userId) {
        return healthProfileRepository.findByUserId(userId).orElse(null);
    }

    public HealthProfile upsert(UUID userId, HealthProfileRequest req) {
        HealthProfile profile = healthProfileRepository.findByUserId(userId).orElse(null);

        if (profile == null) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
            profile = new HealthProfile();
            profile.setUser(user);
        }

        if (req.height != null) profile.setHeight(req.height);
        if (req.weight != null) profile.setWeight(req.weight);
        if (req.bloodType != null) profile.setBloodType(req.bloodType);
        if (req.allergies != null) profile.setAllergies(req.allergies);
        if (req.medicalConditions != null) profile.setMedicalConditions(req.medicalConditions);
        if (req.emergencyContactName != null) profile.setEmergencyContactName(req.emergencyContactName);
        if (req.emergencyContactPhone != null) profile.setEmergencyContactPhone(req.emergencyContactPhone);

        return healthProfileRepository.save(profile);
    }
}
