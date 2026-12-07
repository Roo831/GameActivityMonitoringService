package com.poptsov.gameactivitymonitoringservice.repository;

import com.poptsov.gameactivitymonitoringservice.model.StrongSignals;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class StrongSignalsRepository {

    private final Path filePath;
    private final List<StrongSignals> signals = new CopyOnWriteArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public StrongSignalsRepository() {
        this.filePath = Path.of("/app/server_logs/strong_signals.txt");
        loadFromFile();
    }

    /**
     * Загружает все сигналы из текстового файла при старте
     */
    private void loadFromFile() {
        if (!Files.exists(filePath)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                // Формат: id|gpsCoordinates|player1,player2,player3
                String[] parts = line.split("\\|", 3);
                if (parts.length < 2) {
                    continue;
                }

                try {
                    Long id = Long.parseLong(parts[0]);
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

                    signals.add(new StrongSignals(id, gpsCoordinates, players));
                    
                    if (id >= idGenerator.get()) {
                        idGenerator.set(id + 1);
                    }
                } catch (NumberFormatException e) {
                    // Пропускаем некорректные строки
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load strong signals from file", e);
        }
    }

    /**
     * Сохраняет все сигналы обратно в файл
     */
    private void saveToFile() {
        try {
            // Пишем во временный файл в той же директории
            Path parentDir = filePath.getParent();
            if (parentDir == null) {
                parentDir = Path.of(".");
            }
            Path tempFile = Files.createTempFile(parentDir, "strong_signals_", ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                for (StrongSignals signal : signals) {
                    String playersStr = String.join(",", signal.getPlayers());
                    writer.write(signal.getId() + "|" + signal.getGpsCoordinates() + "|" + playersStr);
                    writer.newLine();
                }
            }

            // Удаляем целевой файл и переименовываем временный
            Files.deleteIfExists(filePath);
            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save strong signals to file", e);
        }
    }

    /**
     * Сохраняет новый сигнал и возвращает его с присвоенным ID
     */
    public StrongSignals save(StrongSignals signal) {
        signal.setId(idGenerator.getAndIncrement());
        signals.add(signal);
        saveToFile();
        return signal;
    }

    /**
     * Возвращает все сохранённые сигналы
     */
    public List<StrongSignals> findAll() {
        return new ArrayList<>(signals);
    }

    /**
     * Возвращает путь к файлу хранения
     */
    public Path getFilePath() {
        return filePath;
    }
}
