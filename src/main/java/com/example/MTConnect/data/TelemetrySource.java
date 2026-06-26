package com.example.MTConnect.data;

import java.util.Map;

/**
 * Единый интерфейс для всех источников данных телеметрии (CSV, Генератор, Профили).
 */
public interface TelemetrySource {

    /**
     * Возвращает следующую порцию данных (аналог одной строки из CSV).
     * @return Map, где ключ - имя параметра (как в mapping-rules.yaml), значение - строковое представление данных.
     */
    Map<String, String> getNextDataRow();

    /**
     * Опционально: метод для сброса источника данных в начальное состояние (полезно для UI).
     */
    default void reset() {
        // По умолчанию ничего не делает, может быть переопределен
    }
}