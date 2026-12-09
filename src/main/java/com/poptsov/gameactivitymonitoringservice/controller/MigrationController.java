package com.poptsov.gameactivitymonitoringservice.controller;

import com.poptsov.gameactivitymonitoringservice.service.MigrationService;
import com.poptsov.gameactivitymonitoringservice.service.MigrationService.MigrationResult;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/migration")
public class MigrationController {

    private final MigrationService migrationService;

    public MigrationController(MigrationService migrationService) {
        this.migrationService = migrationService;
    }

    @PostMapping(value = "/activity/rust", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MigrationResult> migrateRustActivity(@RequestParam("file") MultipartFile file) {
        MigrationResult result = migrationService.migrateActivityLog(file, "rust");
        return ResponseEntity.ok(result);
    }

    @PostMapping(value = "/activity/se", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MigrationResult> migrateSEActivity(@RequestParam("file") MultipartFile file) {
        MigrationResult result = migrationService.migrateActivityLog(file, "engineers");
        return ResponseEntity.ok(result);
    }

    @PostMapping(value = "/strong-signals", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MigrationResult> migrateStrongSignals(@RequestParam("file") MultipartFile file) {
        MigrationResult result = migrationService.migrateStrongSignals(file);
        return ResponseEntity.ok(result);
    }

    @PostMapping(value = "/all", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, MigrationResult>> migrateAll(
            @RequestParam("rustLog") MultipartFile rustLog,
            @RequestParam("seLog") MultipartFile seLog,
            @RequestParam("strongSignals") MultipartFile strongSignals) {

        MigrationResult rustResult = migrationService.migrateActivityLog(rustLog, "rust");
        MigrationResult seResult = migrationService.migrateActivityLog(seLog, "engineers");
        MigrationResult ssResult = migrationService.migrateStrongSignals(strongSignals);

        return ResponseEntity.ok(Map.of(
                "rustActivity", rustResult,
                "seActivity", seResult,
                "strongSignals", ssResult
        ));
    }
}
