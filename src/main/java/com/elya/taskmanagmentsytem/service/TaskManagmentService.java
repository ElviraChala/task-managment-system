package com.elya.taskmanagmentsytem.service;

import com.elya.taskmanagmentsytem.Task;
import com.elya.taskmanagmentsytem.TaskStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskManagmentService {
    private final Map<Long, Task> taskMap;
    private final AtomicLong idCounter;

    public TaskManagmentService() {
        this.taskMap = new HashMap<>();
        this.idCounter = new AtomicLong();
    }

    public Task getTaskById(Long id) {
        if (!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Don't found task with id= " + id);
        }
        return taskMap.get(id);
    }

    public List<Task> findAllTasks() {
        return taskMap.values().stream().toList();
    }

    public Task createTask(Task taskToCreate) {
        if (taskToCreate.id() != null) {
            throw new IllegalStateException("should be empty");
        }
        if (taskToCreate.createDateTime() != null) {
            throw new IllegalStateException("should be empty");
        }
        if (taskToCreate.status() != null) {
            throw new IllegalStateException("should be empty");
        }

        Task newTask = new Task(
                idCounter.incrementAndGet(),
                taskToCreate.creatorId(),
                taskToCreate.assignedUserId(),
                TaskStatus.CREATED,
                LocalDateTime.now(),
                taskToCreate.deadlineDate(),
                taskToCreate.priority()
        );

        taskMap.put(newTask.id(), newTask);
        return newTask;
    }

    public Task updateTask(Long id, Task taskToUpdate) {
        if (!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Don't found task with id= " + id);
        }

        Task task = taskMap.get(id);
        if (!canBeChangedByStatus(task, taskToUpdate)) {
            throw new IllegalArgumentException("Cannot modify task: status = " + task.status());
        }

        Task updatedTask = new Task(
                task.id(),
                taskToUpdate.creatorId(),
                taskToUpdate.assignedUserId(),
                taskToUpdate.status(),
                task.createDateTime(),
                taskToUpdate.deadlineDate(),
                taskToUpdate.priority()
        );

        taskMap.put(task.id(), updatedTask);
        return updatedTask;
    }

    private boolean canBeChangedByStatus(Task currentTask, Task updatedTask) {
        if(!currentTask.status().equals(TaskStatus.DONE)){
            return true;
        }

        return updatedTask.status().equals(TaskStatus.IN_PROGRESS);
    }

    public void deleteTask(Long id) {
        if (!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Don't found task with id= " + id);
        }
        taskMap.remove(id);
    }
}
