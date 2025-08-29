package com.taskmanager.service;

import com.taskmanager.entity.Task;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@Transactional
public class TaskServiceTest {

    @Inject
    TaskService taskService;

    @Test
    public void testCreateTask() {
        Task task = new Task();
        task.title = "Test Task";
        task.description = "Test Description";
        task.status = Task.Status.TODO;

        Task createdTask = taskService.createTask(task);

        assertNotNull(createdTask.id);
        assertEquals("Test Task", createdTask.title);
        assertEquals("Test Description", createdTask.description);
        assertEquals(Task.Status.TODO, createdTask.status);
        assertNotNull(createdTask.createdAt);
        assertNotNull(createdTask.updatedAt);
    }

    @Test
    public void testCreateTaskWithInvalidData() {
        Task task = new Task();
        task.title = ""; // Invalid: empty title
        task.status = Task.Status.TODO;

        assertThrows(ConstraintViolationException.class, () -> {
            taskService.createTask(task);
        });
    }

    @Test
    public void testGetTaskById() {
        Task task = new Task();
        task.title = "Test Task";
        task.status = Task.Status.TODO;
        taskService.createTask(task);

        Task foundTask = taskService.getTaskById(task.id);
        assertNotNull(foundTask);
        assertEquals(task.id, foundTask.id);
        assertEquals("Test Task", foundTask.title);
    }

    @Test
    public void testUpdateTask() {
        Task task = new Task();
        task.title = "Original Title";
        task.status = Task.Status.TODO;
        taskService.createTask(task);

        Task updatedTaskDetails = new Task();
        updatedTaskDetails.title = "Updated Title";
        updatedTaskDetails.description = "Updated Description";
        updatedTaskDetails.status = Task.Status.IN_PROGRESS;

        Task updatedTask = taskService.updateTask(task.id, updatedTaskDetails);

        assertEquals("Updated Title", updatedTask.title);
        assertEquals("Updated Description", updatedTask.description);
        assertEquals(Task.Status.IN_PROGRESS, updatedTask.status);
        // Updated timestamp should be after or equal to creation timestamp
        assertTrue(updatedTask.updatedAt.isAfter(updatedTask.createdAt) ||
                updatedTask.updatedAt.equals(updatedTask.createdAt));
    }

    @Test
    public void testDeleteTask() {
        Task task = new Task();
        task.title = "Task to delete";
        task.status = Task.Status.TODO;
        taskService.createTask(task);

        taskService.deleteTask(task.id);

        assertThrows(jakarta.ws.rs.NotFoundException.class, () -> {
            taskService.getTaskById(task.id);
        });
    }
}