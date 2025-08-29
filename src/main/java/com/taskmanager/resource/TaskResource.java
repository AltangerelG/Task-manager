package com.taskmanager.resource;

import com.taskmanager.dto.TaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.entity.Task;
import com.taskmanager.service.TaskService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Path("/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TaskResource {

    @Inject
    TaskService taskService;

    @Inject
    EntityManager entityManager;

    @GET
    public Response getAllTasks(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        if (page < 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Page number cannot be negative\"}")
                    .build();
        }

        if (size < 1 || size > 100) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Size must be between 1 and 100\"}")
                    .build();
        }

        try {
            List<TaskResponse> tasks = taskService.getAllTasks(page, size)
                    .stream()
                    .map(TaskResponse::new)
                    .collect(Collectors.toList());

            long totalTasks = taskService.getTotalTaskCount();

            return Response.ok()
                    .entity(tasks)
                    .header("X-Total-Count", totalTasks)
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to retrieve tasks: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    @GET
    @Path("/{id}")
    public Response getTaskById(@PathParam("id") Long id) {
        try {
            Task task = taskService.getTaskById(id);
            return Response.ok(new TaskResponse(task)).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to retrieve task: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    @POST
    public Response createTask(@Valid TaskRequest taskRequest) {
        try {
            Task task = new Task();
            task.title = taskRequest.title;
            task.description = taskRequest.description;
            task.status = taskRequest.status != null ? taskRequest.status : Task.Status.TODO;

            Task createdTask = taskService.createTask(task);
            return Response.created(URI.create("/tasks/" + createdTask.id))
                    .entity(new TaskResponse(createdTask))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to create task: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response updateTask(@PathParam("id") Long id, @Valid TaskRequest taskRequest) {
        try {
            Task task = new Task();
            task.title = taskRequest.title;
            task.description = taskRequest.description;
            task.status = taskRequest.status;

            Task updatedTask = taskService.updateTask(id, task);
            return Response.ok(new TaskResponse(updatedTask)).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to update task: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    @PATCH
    @Path("/{id}/status")
    public Response updateTaskStatus(@PathParam("id") Long id, Task.Status status) {
        try {
            Task updatedTask = taskService.updateTaskStatus(id, status);
            return Response.ok(new TaskResponse(updatedTask)).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to update task status: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteTask(@PathParam("id") Long id) {
        try {
            taskService.deleteTask(id);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to delete task: " + e.getMessage() + "\"}")
                    .build();
        }
    }

    @DELETE
    @Path("/clear-test-data")
    @Transactional
    public Response clearTestData() {
        // This method is for testing purposes only
        entityManager.createQuery("DELETE FROM Task").executeUpdate();
        return Response.noContent().build();
    }
}