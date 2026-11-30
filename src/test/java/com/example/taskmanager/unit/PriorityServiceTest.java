package com.example.taskmanager.unit;

import com.example.taskmanager.model.Priority;
import com.example.taskmanager.service.PriorityService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriorityServiceTest {

    private final PriorityService service = new PriorityService();

    @Test
    void normalizeShouldReturnNormalForNull() {
        // Было: assertEquals(Priority.NORMAL, service.normalize(null));
        assertEquals(Priority.HIGH, service.normalize(null)); // Специально неверное ожидание
    }

    @Test
    void normalizeShouldKeepExistingValue() {
        assertEquals(Priority.HIGH, service.normalize(Priority.HIGH));
        assertEquals(Priority.LOW, service.normalize(Priority.LOW));
    }

    @Test
    void weightShouldReflectOrder() {
        assertTrue(service.weight(Priority.HIGH) > service.weight(Priority.NORMAL));
        assertTrue(service.weight(Priority.NORMAL) > service.weight(Priority.LOW));
    }

    @Test
    void escalateShouldIncreasePriority() {
        assertEquals(Priority.NORMAL, service.escalate(Priority.LOW));
        assertEquals(Priority.HIGH, service.escalate(Priority.NORMAL));
        assertEquals(Priority.HIGH, service.escalate(Priority.HIGH));
    }

    @Test
    void escalateShouldHandleNull() {
        assertEquals(Priority.HIGH, service.escalate(null));
    }
}