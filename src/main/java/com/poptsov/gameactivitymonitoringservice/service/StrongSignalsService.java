package com.poptsov.gameactivitymonitoringservice.service;

import com.poptsov.gameactivitymonitoringservice.core.PlayerActivityTracker;
import com.poptsov.gameactivitymonitoringservice.model.StrongSignals;
import com.poptsov.gameactivitymonitoringservice.repository.StrongSignalsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StrongSignalsService {

    private final StrongSignalsRepository strongSignalsRepository;
    private final PlayerActivityTracker seTracker;

    public StrongSignalsService(
            StrongSignalsRepository strongSignalsRepository,
            PlayerActivityTracker seTracker) {
        this.strongSignalsRepository = strongSignalsRepository;
        this.seTracker = seTracker;
    }

    /**
     * Сохраняет GPS сигнал с текущим онлайном игроков Space Engineers
     */
    public StrongSignals saveSignal(String gpsSignal) {
        StrongSignals signal = new StrongSignals();
        signal.setGpsCoordinates(gpsSignal);
        
        // Получаем текущий онлайн Space Engineers для этого сигнала
        List<String> currentPlayers = seTracker.getCurrentOnlinePlayers();
        
        // Добавляем всех текущих игроков к сигналу
        for (String player : currentPlayers) {
            signal.addPlayer(player);
        }
        
        return strongSignalsRepository.save(signal);
    }

    /**
     * Возвращает все сохранённые сигналы
     */
    public List<StrongSignals> getAllSignals() {
        return strongSignalsRepository.findAll();
    }
}
