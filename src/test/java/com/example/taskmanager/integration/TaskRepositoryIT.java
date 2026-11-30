package com.example.taskmanager.integration;

import com.example.taskmanager.model.Priority;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TaskRepositoryIT {

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void clean() {
        repository.clear();
    }

    @Test
    void saveShouldAssignId() {
        Task saved = repository.save(new Task(null, "a", "d", Priority.LOW));
        assertNotNull(saved.getId());
    }

    @Test
    void findByIdShouldReturnSavedTask() {
        Task saved = repository.save(new Task(null, "a", "d", Priority.LOW));
        assertTrue(repository.findById(saved.getId()).isPresent());
    }

    @Test
    void findAllShouldReturnAllSaved() {
        repository.save(new Task(null, "a", "d", Priority.LOW));
        repository.save(new Task(null, "b", "d", Priority.HIGH));
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void deleteByIdShouldRemove() {
        Task saved = repository.save(new Task(null, "a", "d", Priority.LOW));
        assertTrue(repository.deleteById(saved.getId()));
        assertTrue(repository.findById(saved.getId()).isEmpty());
    }

    @Test
    void deleteByIdShouldReturnFalseWhenMissing() {
        assertFalse(repository.deleteById(12345L));
    }
}
