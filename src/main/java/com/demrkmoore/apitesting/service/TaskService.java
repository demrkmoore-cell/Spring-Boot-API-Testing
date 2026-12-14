package com.demrkmoore.apitesting.service;

import com.demrkmoore.apitesting.model.Task;
import com.demrkmoore.apitesting.dto.TaskRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    public Task getTaskById(Long id) {
        return tasks.get(id);
    }

    public Task createTask(TaskRequest request) {
        Long id = idGenerator.getAndIncrement();

        Task task = new Task(
                id,
                request.getTitle(),
                request.getDescription(),
                request.isCompleted()
        );

        tasks.put(id, task);
        return task;
    }

    public Task updateTask(Long id, TaskRequest request) {
        if (!tasks.containsKey(id)) {
            return null;
        }

        Task updatedTask = new Task(
                id,
                request.getTitle(),
                request.getDescription(),
                request.isCompleted()
        );

        tasks.put(id, updatedTask);
        return updatedTask;
    }

    public boolean deleteTask(Long id) {
        return tasks.remove(id) != null;
    }
}
