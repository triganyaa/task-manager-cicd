package com.example.taskmanager.unit;

import com.example.taskmanager.model.Priority;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.service.PriorityService;
import com.example.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(repository, new PriorityService());
    }

    @Test
    void createShouldRejectBlankTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("   ", "desc"));
        verifyNoInteractions(repository);
    }

    @Test
    void createShouldSaveTaskWithNormalPriority() {
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task task = service.create("Write report", "Some description");

        assertEquals("Write report", task.getTitle());
        assertEquals(Priority.NORMAL, task.getPriority());
        verify(repository).save(any(Task.class));
    }

    @Test
    void completeShouldMarkTaskCompleted() {
        Task task = new Task(1L, "t", "d", Priority.LOW);
        when(repository.findById(1L)).thenReturn(Optional.of(task));
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = service.complete(1L);

        assertTrue(result.isCompleted());
    }

    @Test
    void completeShouldThrowWhenTaskMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.complete(42L));
    }

    @Test
    void escalatePriorityShouldIncreaseValue() {
        Task task = new Task(1L, "t", "d", Priority.LOW);
        when(repository.findById(1L)).thenReturn(Optional.of(task));
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = service.escalatePriority(1L);

        assertEquals(Priority.NORMAL, result.getPriority());
    }
}