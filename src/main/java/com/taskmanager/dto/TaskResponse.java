package com.taskmanager.dto;

import com.taskmanager.entity.Task;
import java.time.LocalDateTime;

public class TaskResponse {

    public Long id;
    public String title;
    public String description;
    public Task.Status status;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;

    public TaskResponse() {
    }

    public TaskResponse(Task task) {
        this.id = task.id;
        this.title = task.title;
        this.description = task.description;
        this.status = task.status;
        this.createdAt = task.createdAt;
        this.updatedAt = task.updatedAt;
    }
}