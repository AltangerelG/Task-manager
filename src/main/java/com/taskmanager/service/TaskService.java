package com.taskmanager.service;

import com.taskmanager.entity.Task;
import com.taskmanager.repository.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class TaskService {

    @Inject
    TaskRepository taskRepository;

    public List<Task> getAllTasks(int page, int size) {
        return taskRepository.findAllPaginated(page, size);
    }

    public long getTotalTaskCount() {
        return taskRepository.countAllTasks();
    }

    public Task getTaskById(Long id) {
        return taskRepository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Task not found with id: " + id));
    }

    @Transactional
    public Task createTask(@Valid Task task) {
        taskRepository.persist(task);
        return task;
    }

    @Transactional
    public Task updateTask(Long id, @Valid Task taskDetails) {
        Task task = getTaskById(id);

        if (taskDetails.title != null) {
            task.title = taskDetails.title;
        }

        if (taskDetails.description != null) {
            task.description = taskDetails.description;
        }

        if (taskDetails.status != null) {
            task.status = taskDetails.status;
        }

        // Force update timestamp
        task.updatedAt = LocalDateTime.now();

        taskRepository.persist(task);
        return task;
    }

    @Transactional
    public Task updateTaskStatus(Long id, Task.Status status) {
        Task task = getTaskById(id);
        task.status = status;
        taskRepository.persist(task);
        return task;
    }

    @Transactional
    public void deleteTask(Long id) {
        Task task = getTaskById(id);
        taskRepository.delete(task);
    }
}