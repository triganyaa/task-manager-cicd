package com.example.taskmanager.service;

import com.example.taskmanager.model.Priority;
import org.springframework.stereotype.Service;

@Service
public class PriorityService {

    /**
     * Нормализует приоритет:
     *  - null            -> NORMAL
     *  - HIGH / NORMAL / LOW -> без изменений
     */
    public Priority normalize(Priority priority) {
        return priority == null ? Priority.NORMAL : priority;
    }

    /**
     * Возвращает числовой вес приоритета для сортировки.
     */
    public int weight(Priority priority) {
        Priority p = normalize(priority);
        return switch (p) {
            case HIGH -> 3;
            case NORMAL -> 2;
            case LOW -> 1;
        };
    }

    /**
     * Повышает приоритет на один шаг: LOW -> NORMAL -> HIGH -> HIGH.
     */
    public Priority escalate(Priority priority) {
        Priority p = normalize(priority);
        return switch (p) {
            case LOW -> Priority.NORMAL;
            case NORMAL -> Priority.HIGH;
            case HIGH -> Priority.HIGH;
        };
    }
}