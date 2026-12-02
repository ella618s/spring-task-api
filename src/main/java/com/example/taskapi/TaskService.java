package com.example.taskapi;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> findAll(Long ownerId) {
        return repository.findByOwnerId(ownerId);
    }

    public Optional<Task> findById(Long id, Long ownerId) {
        return repository.findByIdAndOwnerId(id, ownerId);
    }

    public Task create(Task task, Long ownerId) {
        task.setOwnerId(ownerId);
        return repository.save(task);
    }

    public Optional<Task> update(Long id, Task input, Long ownerId) {
        return repository.findByIdAndOwnerId(id, ownerId).map(task -> {
            task.setTitle(input.getTitle());
            task.setDone(input.isDone());
            return repository.save(task);
        });
    }

    public boolean delete(Long id, Long ownerId) {
        return repository.findByIdAndOwnerId(id, ownerId).map(task -> {
            repository.delete(task);
            return true;
        }).orElse(false);
    }
}