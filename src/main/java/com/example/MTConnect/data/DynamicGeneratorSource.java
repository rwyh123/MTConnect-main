package com.example.MTConnect.data;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Component("dynamicTelemetrySource")
public class DynamicGeneratorSource implements TelemetrySource {

    private final GeneratorProperties settings;

    // Глобальные настройки из application.yml (теперь только тумблер и шанс)
    private boolean dangerModeEnabled;
    private double dangerChance;

    public DynamicGeneratorSource(
            GeneratorProperties settings,
            @Value("${sim.danger.enabled:false}") boolean dangerModeEnabled,
            @Value("${sim.danger.chance:0.10}") double dangerChance
    ) {
        this.settings = settings;
        this.dangerModeEnabled = dangerModeEnabled;
        this.dangerChance = dangerChance;
    }

    // --- Методы для управления из UI (Thymeleaf) ---
    public void setDangerModeEnabled(boolean dangerModeEnabled) {
        this.dangerModeEnabled = dangerModeEnabled;
    }
    public boolean isDangerModeEnabled() {
        return dangerModeEnabled;
    }

    public void setDangerChance(double dangerChance) {
        this.dangerChance = dangerChance;
    }
    public double getDangerChance() {
        return dangerChance;
    }
    // -----------------------------------------------

    @Override
    public Map<String, String> getNextDataRow() {
        Map<String, String> data = new HashMap<>();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // 1. Генерация числовых значений (Samples)
        if (settings.getRanges() != null) {
            for (Map.Entry<String, GeneratorProperties.RangeConfig> entry : settings.getRanges().entrySet()) {
                String key = entry.getKey();
                GeneratorProperties.RangeConfig config = entry.getValue();

                double value = random.nextDouble(config.getMin(), config.getMax());

                // 2. Логика аварии: проверяем глобальный тумблер и шанс
                if (dangerModeEnabled && random.nextDouble() <= dangerChance) {
                    // Используем ИНДИВИДУАЛЬНЫЙ множитель из generator-settings.yml
                    value *= config.getMultiplier();
                }

                data.put(key, String.format(java.util.Locale.US, "%.2f", value));
            }
        }

        // 3. Генерация дискретных состояний (Events)
        if (settings.getStates() != null) {
            for (Map.Entry<String, List<String>> entry : settings.getStates().entrySet()) {
                String key = entry.getKey();
                List<String> possibleStates = entry.getValue();

                if (!possibleStates.isEmpty()) {
                    int randomIndex = random.nextInt(possibleStates.size());
                    data.put(key, possibleStates.get(randomIndex));
                }
            }
        }

        // 4. Аварийные остановки в опасном режиме
        if (dangerModeEnabled && random.nextDouble() <= (dangerChance * 0.5)) {
            data.put("estop", "TRIGGERED");
            data.put("Execution", "INTERRUPTED");
        }

        return data;
    }

    @Override
    public void reset() {
        // Сброс в безопасное состояние
        this.dangerModeEnabled = false;
    }
}