package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository repository;
    private final PriorityService priorityService;

    public TaskService(TaskRepository repository, PriorityService priorityService) {
        this.repository = repository;
        this.priorityService = priorityService;
    }

    public Task create(String title, String description) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        Task task = new Task(null, title.trim(), description, priorityService.normalize(null));
        return repository.save(task);
    }

    public Optional<Task> findById(Long id) {
        return repository.findById(id);
    }

    public List<Task> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator
                        .comparingInt((Task t) -> priorityService.weight(t.getPriority()))
                        .reversed()
                        .thenComparing(Task::getId))
                .toList();
    }

    public Task complete(Long id) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        task.setCompleted(true);
        return repository.save(task);
    }

    public Task changePriority(Long id, com.example.taskmanager.model.Priority priority) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        task.setPriority(priorityService.normalize(priority));
        return repository.save(task);
    }

    public Task escalatePriority(Long id) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        task.setPriority(priorityService.escalate(task.getPriority()));
        return repository.save(task);
    }

    public boolean delete(Long id) {
        return repository.deleteById(id);
    }
}