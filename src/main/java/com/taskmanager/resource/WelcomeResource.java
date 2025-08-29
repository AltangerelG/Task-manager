package com.taskmanager.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class WelcomeResource {

    @GET
    public Response welcome() {
        String welcomeMessage = """
                {
                    "message": "Welcome to Task Management API",
                    "version": "1.0.0",
                    "endpoints": {
                        "tasks": "/tasks",
                        "get_all_tasks": "GET /tasks",
                        "get_task": "GET /tasks/{id}",
                        "create_task": "POST /tasks",
                        "update_task": "PUT /tasks/{id}",
                        "update_task_status": "PATCH /tasks/{id}/status",
                        "delete_task": "DELETE /tasks/{id}"
                    },
                    "documentation": "See README.md for detailed API documentation"
                }
                """;

        return Response.ok(welcomeMessage).build();
    }
}