package com.demrkmoore.apitesting;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskApiIntegrationTests {

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void shouldCreateTask() throws Exception {
        HttpResponse<String> response = send(
                "POST",
                "/api/tasks",
                """
                {
                    "title": "Integration test task",
                    "description": "Testing task creation",
                    "completed": false
                }
                """
        );

        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("Integration test task"));
    }

    @Test
    void shouldRetrieveAllTasks() throws Exception {
        createTask();

        HttpResponse<String> response =
                send("GET", "/api/tasks", null);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Integration test task"));
    }

    @Test
    void shouldRetrieveTaskById() throws Exception {
        String taskId = createTask();

        HttpResponse<String> response =
                send("GET", "/api/tasks/" + taskId, null);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Integration test task"));
    }

    @Test
    void shouldUpdateTask() throws Exception {
        String taskId = createTask();

        HttpResponse<String> response = send(
                "PUT",
                "/api/tasks/" + taskId,
                """
                {
                    "title": "Updated integration test task",
                    "description": "Testing task updates",
                    "completed": true
                }
                """
        );

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Updated integration test task"));
        assertTrue(response.body().contains("\"completed\":true"));
    }

    @Test
    void shouldDeleteTask() throws Exception {
        String taskId = createTask();

        HttpResponse<String> response =
                send("DELETE", "/api/tasks/" + taskId, null);

        assertEquals(204, response.statusCode());
    }

    @Test
    void shouldReturnNotFoundForDeletedTask() throws Exception {
        String taskId = createTask();

        send("DELETE", "/api/tasks/" + taskId, null);

        HttpResponse<String> response =
                send("GET", "/api/tasks/" + taskId, null);

        assertEquals(404, response.statusCode());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingTask() throws Exception {
        HttpResponse<String> response = send(
                "PUT",
                "/api/tasks/999999",
                """
                {
                    "title": "Missing task",
                    "description": "Testing missing resource handling",
                    "completed": false
                }
                """
        );

        assertEquals(404, response.statusCode());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingTask() throws Exception {
        HttpResponse<String> response =
                send("DELETE", "/api/tasks/999999", null);

        assertEquals(404, response.statusCode());
    }

    @Test
    void shouldRejectBlankTaskTitle() throws Exception {
        HttpResponse<String> response = send(
                "POST",
                "/api/tasks",
                """
                {
                    "title": "   ",
                    "description": "Blank title test",
                    "completed": false
                }
                """
        );

        assertEquals(400, response.statusCode());
    }

    @Test
    void shouldRejectOversizedTitleAndDescription() throws Exception {
        String longTitle = "T".repeat(101);

        HttpResponse<String> titleResponse = send(
                "POST",
                "/api/tasks",
                """
                {
                    "title": "%s",
                    "description": "Long title test",
                    "completed": false
                }
                """.formatted(longTitle)
        );

        assertEquals(400, titleResponse.statusCode());

        String longDescription = "D".repeat(501);

        HttpResponse<String> descriptionResponse = send(
                "POST",
                "/api/tasks",
                """
                {
                    "title": "Description test",
                    "description": "%s",
                    "completed": false
                }
                """.formatted(longDescription)
        );

        assertEquals(400, descriptionResponse.statusCode());
    }

    private String createTask() throws Exception {
        HttpResponse<String> response = send(
                "POST",
                "/api/tasks",
                """
                {
                    "title": "Integration test task",
                    "description": "Testing task operations",
                    "completed": false
                }
                """
        );

        assertEquals(201, response.statusCode());

        Matcher matcher = Pattern.compile("\"id\":(\\d+)")
                .matcher(response.body());

        assertTrue(matcher.find(), "Created task should contain an ID");

        return matcher.group(1);
    }

    private HttpResponse<String> send(
            String method,
            String path,
            String body
    ) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json");

        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(body)
            );
        }

        return client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }
}
