package com.example.MTConnect.data;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "generator.dynamic")
public class GeneratorProperties {

    // Убрали globalDangerChance, так как теперь он живет в application.yml и инжектится напрямую в генератор

    private Map<String, RangeConfig> ranges = new HashMap<>();
    private Map<String, List<String>> states = new HashMap<>();

    public Map<String, RangeConfig> getRanges() { return ranges; }
    public void setRanges(Map<String, RangeConfig> ranges) { this.ranges = ranges; }

    public Map<String, List<String>> getStates() { return states; }
    public void setStates(Map<String, List<String>> states) { this.states = states; }

    // Вложенный класс для структуры {min, max, multiplier} остается без изменений
    public static class RangeConfig {
        private double min;
        private double max;
        private double multiplier = 1.0;

        public double getMin() { return min; }
        public void setMin(double min) { this.min = min; }

        public double getMax() { return max; }
        public void setMax(double max) { this.max = max; }

        public double getMultiplier() { return multiplier; }
        public void setMultiplier(double multiplier) { this.multiplier = multiplier; }
    }
}