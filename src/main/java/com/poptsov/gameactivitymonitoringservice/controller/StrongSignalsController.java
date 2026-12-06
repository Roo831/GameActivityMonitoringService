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

    /**
     * POST: Принимает GPS сигнал в виде String строки
     */
    @PostMapping
    public ResponseEntity<StrongSignals> postSignal(@RequestBody String gpsSignal) {
        StrongSignals savedSignal = strongSignalsService.saveSignal(gpsSignal);
        return ResponseEntity.ok(savedSignal);
    }

    /**
     * GET: Возвращает ВЕСЬ список сигналов и игроков
     */
    @GetMapping
    public ResponseEntity<List<StrongSignals>> getAllSignals() {
        List<StrongSignals> signals = strongSignalsService.getAllSignals();
        return ResponseEntity.ok(signals);
    }
}
