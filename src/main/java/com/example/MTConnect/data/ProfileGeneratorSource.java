package com.example.MTConnect.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Component("profileTelemetrySource")
public class ProfileGeneratorSource implements TelemetrySource {

    private final ObjectMapper objectMapper;
    private final String profilePath;
    private final boolean loopAtEof;

    private ProfileData profileData;
    private final AtomicInteger currentIndex = new AtomicInteger(0);

    public ProfileGeneratorSource(
            ObjectMapper objectMapper,
            // Путь выносится в настройки
            @Value("${sim.profile.path:profiles/circle_picture.json}") String profilePath,
            @Value("${sim.loopAtEof:true}") boolean loopAtEof
    ) {
        this.objectMapper = objectMapper;
        this.profilePath = profilePath;
        this.loopAtEof = loopAtEof;
    }

    @PostConstruct
    public void loadProfile() {
        try {
            ClassPathResource resource = new ClassPathResource(profilePath);
            if (!resource.exists()) {
                throw new IOException("Файл траектории не найден: " + profilePath);
            }
            try (InputStream is = resource.getInputStream()) {
                profileData = objectMapper.readValue(is, ProfileData.class);
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки файла картинки", e);
        }
    }

    @Override
    public Map<String, String> getNextDataRow() {
        if (profileData == null || profileData.getTrajectory() == null || profileData.getTrajectory().isEmpty()) {
            return null;
        }

        // Получаем индекс следующей точки с учетом зацикливания картинки
        int index = currentIndex.getAndUpdate(i -> {
            int next = i + 1;
            return (next >= profileData.getTrajectory().size() && loopAtEof) ? 0 : next;
        });

        if (index >= profileData.getTrajectory().size()) {
            return null;
        }

        Map<String, String> row = new HashMap<>();

        // 1. Добавляем статичные параметры (Execution и т.д.)
        if (profileData.getConstants() != null) {
            row.putAll(profileData.getConstants());
        }

        // 2. Добавляем координаты Position для текущего кадра
        List<String> columns = profileData.getColumns();
        List<Double> currentPoint = profileData.getTrajectory().get(index);

        int limit = Math.min(columns.size(), currentPoint.size());
        for (int i = 0; i < limit; i++) {
            // Форматируем с точкой для соответствия стандартам парсинга
            row.put(columns.get(i), String.format(java.util.Locale.US, "%.4f", currentPoint.get(i)));
        }

        return row;
    }

    @Override
    public void reset() {
        currentIndex.set(0);
    }

    // Внутренний DTO класс для удобного маппинга JSON
    public static class ProfileData {
        private Map<String, String> constants;
        private List<String> columns;
        private List<List<Double>> trajectory;

        public Map<String, String> getConstants() { return constants; }
        public void setConstants(Map<String, String> constants) { this.constants = constants; }
        public List<String> getColumns() { return columns; }
        public void setColumns(List<String> columns) { this.columns = columns; }
        public List<List<Double>> getTrajectory() { return trajectory; }
        public void setTrajectory(List<List<Double>> trajectory) { this.trajectory = trajectory; }
    }
}