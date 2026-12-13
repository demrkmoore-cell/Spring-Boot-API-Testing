package com.demrkmoore.apitesting.controller;

import com.demrkmoore.apitesting.dto.TaskRequest;
import com.demrkmoore.apitesting.model.Task;
import com.demrkmoore.apitesting.service.TaskService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void shouldReturnAllTasks() throws Exception {
        when(taskService.getAllTasks()).thenReturn(List.of());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldCreateTask() throws Exception {
        Task task = new Task(
                1L,
                "Complete API tests",
                "Test Spring Boot endpoints",
                false
        );

        when(taskService.createTask(any(TaskRequest.class)))
                .thenReturn(task);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Complete API tests",
                                    "description": "Test Spring Boot endpoints",
                                    "completed": false
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Complete API tests"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void shouldReturnNotFoundForMissingTask() throws Exception {
        when(taskService.getTaskById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectBlankTaskTitle() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "   ",
                                    "description": "Invalid task"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectTaskTitleExceeding100Characters() throws Exception {
        String longTitle = "A".repeat(101);
        String json = "{\"title\":\"" + longTitle + "\"}";

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectDescriptionExceeding500Characters() throws Exception {
        String longDescription = "A".repeat(501);
        String json = "{\"title\":\"Valid title\",\"description\":\""
                + longDescription + "\"}";

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
