package com.poptsov.gameactivitymonitoringservice.service;

import com.poptsov.gameactivitymonitoringservice.model.ActivityEventEntity;
import com.poptsov.gameactivitymonitoringservice.model.StrongSignals;
import com.poptsov.gameactivitymonitoringservice.repository.ActivityEventRepository;
import com.poptsov.gameactivitymonitoringservice.repository.StrongSignalsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class MigrationService {

    private final ActivityEventRepository activityEventRepository;
    private final StrongSignalsRepository strongSignalsRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public MigrationService(ActivityEventRepository activityEventRepository,
                            StrongSignalsRepository strongSignalsRepository) {
        this.activityEventRepository = activityEventRepository;
        this.strongSignalsRepository = strongSignalsRepository;
    }

    /**
     * Миграция данных активности игроков из текстового лога
     * Формат: [timestamp] [ACTION] nickname
     */
    @Transactional
    public MigrationResult migrateActivityLog(MultipartFile file, String game) {
        List<ActivityEventEntity> events = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                try {
                    // Парсим формат: [2026-12-07 10:00:00] [CONNECT] PlayerName
                    if (!line.startsWith("[") || !line.contains("]")) continue;

                    int closeBracket1 = line.indexOf("]");
                    String timestampStr = line.substring(1, closeBracket1);
                    LocalDateTime timestamp = LocalDateTime.parse(timestampStr, FORMATTER);

                    int openBracket2 = line.indexOf("[", closeBracket1);
                    int closeBracket2 = line.indexOf("]", openBracket2);
                    String action = line.substring(openBracket2 + 1, closeBracket2);

                    String nickname = line.substring(closeBracket2 + 1).trim();

                    ActivityEventEntity event = new ActivityEventEntity(timestamp, action, nickname, game);
                    events.add(event);
                    successCount++;
                } catch (Exception e) {
                    errorCount++;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to read activity log file", e);
        }

        if (!events.isEmpty()) {
            activityEventRepository.saveAll(events);
        }

        return new MigrationResult(successCount, errorCount, "activity");
    }

    /**
     * Миграция Strong Signals из текстового файла
     * Формат: id|gpsCoordinates|player1,player2,player3
     */
    @Transactional
    public MigrationResult migrateStrongSignals(MultipartFile file) {
        List<StrongSignals> signals = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                try {
                    // Парсим формат: id|gpsCoordinates|player1,player2
                    String[] parts = line.split("\\|", 3);
                    if (parts.length < 2) continue;

                    String gpsCoordinates = parts[1];
                    List<String> players = new ArrayList<>();

                    if (parts.length == 3 && !parts[2].isEmpty()) {
                        String[] playerArray = parts[2].split(",");
                        for (String player : playerArray) {
                            if (!player.trim().isEmpty()) {
                                players.add(player.trim());
                            }
                        }
                    }

                    StrongSignals signal = new StrongSignals(gpsCoordinates);
                    signal.setPlayers(players);
                    signals.add(signal);
                    successCount++;
                } catch (Exception e) {
                    errorCount++;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to read strong signals file", e);
        }

        if (!signals.isEmpty()) {
            strongSignalsRepository.saveAll(signals);
        }

        return new MigrationResult(successCount, errorCount, "strong_signals");
    }

    public record MigrationResult(int successCount, int errorCount, String dataType) {}
}
