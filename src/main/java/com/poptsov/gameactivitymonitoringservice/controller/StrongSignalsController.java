package com.poptsov.gameactivitymonitoringservice.controller;

import com.poptsov.gameactivitymonitoringservice.model.StrongSignals;
import com.poptsov.gameactivitymonitoringservice.service.StrongSignalsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/strong-signals")
public class StrongSignalsController {

    private final StrongSignalsService strongSignalsService;

    public StrongSignalsController(StrongSignalsService strongSignalsService) {
        this.strongSignalsService = strongSignalsService;
    }

    @PostMapping
    public ResponseEntity<StrongSignals> postSignal(@RequestBody String gpsSignal) {
        StrongSignals savedSignal = strongSignalsService.saveSignal(gpsSignal);
        return ResponseEntity.ok(savedSignal);
    }

    @GetMapping
    public ResponseEntity<List<StrongSignals>> getAllSignals() {
        List<StrongSignals> signals = strongSignalsService.getAllSignals();
        return ResponseEntity.ok(signals);
    }
}
