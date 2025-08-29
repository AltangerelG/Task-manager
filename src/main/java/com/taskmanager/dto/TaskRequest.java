package com.taskmanager.dto;

import com.taskmanager.entity.Task;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TaskRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title cannot exceed 100 characters")
    public String title;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    public String description;

    public Task.Status status;

    public TaskRequest() {
    }

    public TaskRequest(String title, String description, Task.Status status) {
        this.title = title;
        this.description = description;
        this.status = status;
    }
}