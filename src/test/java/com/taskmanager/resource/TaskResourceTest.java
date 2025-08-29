package com.taskmanager.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

@QuarkusTest
public class TaskResourceTest {

    @BeforeEach
    public void clearDatabase() {
        // Clear the database before each test to avoid conflicts
        RestAssured.given()
                .when().delete("/tasks/clear-test-data")
                .then()
                .statusCode(204);
    }

    private Long createTestTask(String title, String description, String status) {
        String taskJson = String.format("""
                {
                    "title": "%s",
                    "description": "%s",
                    "status": "%s"
                }
                """, title, description, status);

        Response response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(taskJson)
                .when().post("/tasks")
                .then()
                .statusCode(201)
                .extract().response();

        return response.jsonPath().getLong("id");
    }

    @Test
    public void testGetAllTasks() {
        // Create a test task first
        createTestTask("Test Task", "Test Description", "TODO");

        RestAssured.given()
                .when().get("/tasks")
                .then()
                .statusCode(200)
                .body("$.size()", greaterThanOrEqualTo(1))
                .header("X-Total-Count", notNullValue());
    }

    @Test
    public void testGetTaskById() {
        Long taskId = createTestTask("Test Task for Get", "Test Description", "TODO");

        RestAssured.given()
                .when().get("/tasks/" + taskId)
                .then()
                .statusCode(200)
                .body("id", equalTo(taskId.intValue()))
                .body("title", equalTo("Test Task for Get"));
    }

    @Test
    public void testCreateTask() {
        String taskJson = """
                {
                    "title": "New Test Task",
                    "description": "Test Description",
                    "status": "TODO"
                }
                """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(taskJson)
                .when().post("/tasks")
                .then()
                .statusCode(201)
                .body("title", equalTo("New Test Task"))
                .body("id", notNullValue());
    }

    @Test
    public void testCreateTaskWithInvalidData() {
        String invalidTaskJson = """
                {
                    "title": "",
                    "description": "Test Description",
                    "status": "TODO"
                }
                """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(invalidTaskJson)
                .when().post("/tasks")
                .then()
                .statusCode(400);
    }

    @Test
    public void testUpdateTask() {
        Long taskId = createTestTask("Task to Update", "Original Description", "TODO");

        String updateJson = """
                {
                    "title": "Updated Task",
                    "description": "Updated Description",
                    "status": "IN_PROGRESS"
                }
                """;

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(updateJson)
                .when().put("/tasks/" + taskId)
                .then()
                .statusCode(200)
                .body("title", equalTo("Updated Task"))
                .body("status", equalTo("IN_PROGRESS"));
    }

    @Test
    public void testUpdateTaskStatus() {
        Long taskId = createTestTask("Task for Status Update", "Test Description", "TODO");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("\"DONE\"")
                .when().patch("/tasks/" + taskId + "/status")
                .then()
                .statusCode(200)
                .body("status", equalTo("DONE"));
    }

    @Test
    public void testDeleteTask() {
        Long taskId = createTestTask("Task to Delete", "Test Description", "TODO");

        RestAssured.given()
                .when().delete("/tasks/" + taskId)
                .then()
                .statusCode(204);

        RestAssured.given()
                .when().get("/tasks/" + taskId)
                .then()
                .statusCode(404);
    }

    @Test
    public void testConcurrentRequests() {
        int numberOfRequests = 200;

        java.util.stream.IntStream.range(0, numberOfRequests).parallel().forEach(i -> {
            RestAssured.given()
                    .when().get("/tasks")
                    .then()
                    .statusCode(200);
        });
    }
}