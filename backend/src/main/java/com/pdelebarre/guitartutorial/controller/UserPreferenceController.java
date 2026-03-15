package com.pdelebarre.guitartutorial.controller;

import com.pdelebarre.guitartutorial.dto.ApiResponse;
import com.pdelebarre.guitartutorial.entity.UserPreference;
import com.pdelebarre.guitartutorial.service.UserPreferenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/preferences")
@RequiredArgsConstructor
public class UserPreferenceController {

    private final UserPreferenceService userPreferenceService;

    @GetMapping("/")
    public ResponseEntity<ApiResponse<List<UserPreference>>> getAllPreferences() {
        log.debug("GET /api/preferences/");
        List<UserPreference> preferences = userPreferenceService.getAllPreferences();
        return ResponseEntity.ok(ApiResponse.success(preferences));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<UserPreference>> getPreference(@PathVariable String slug) {
        log.debug("GET /api/preferences/{}", slug);
        UserPreference preference = userPreferenceService.getPreference(slug);
        return ResponseEntity.ok(ApiResponse.success(preference));
    }

    @PutMapping("/{slug}")
    public ResponseEntity<ApiResponse<UserPreference>> upsertPreference(
            @PathVariable String slug,
            @RequestBody UserPreference preference) {
        log.debug("PUT /api/preferences/{}", slug);
        UserPreference saved = userPreferenceService.upsertPreference(slug, preference);
        return ResponseEntity.ok(ApiResponse.success(saved));
    }
}
