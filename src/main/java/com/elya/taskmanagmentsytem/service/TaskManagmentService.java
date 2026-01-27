package com.elya.taskmanagmentsytem.service;

import com.elya.taskmanagmentsytem.Task;
import com.elya.taskmanagmentsytem.TaskPriority;
import com.elya.taskmanagmentsytem.TaskStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class TaskManagmentService {
    private final Map<Long, Task> taskMap = Map.of(
            1L, new Task(
                    1L,
                    1L,
                    1L,
                    TaskStatus.CREATED,
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(3),
                    TaskPriority.HIGH
            ),
            2L, new Task(
                    2L,
                    2L,
                    2L,
                    TaskStatus.IN_PROGRESS,
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(5),
                    TaskPriority.HIGH
            ),
            3L, new Task(
                    3L,
                    3L,
                    3L,
                    TaskStatus.CREATED,
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(3),
                    TaskPriority.MEDIUM
            ),
            4L, new Task(
                    4L,
                    4L,
                    4L,
                    TaskStatus.DONE,
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(3),
                    TaskPriority.LOW
            )
    );

    public Task getTaskById(Long id) {
        if (!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Don't found task with id= " + id);
        }
        return taskMap.get(id);
    }

    public List<Task> findAllTasks() {
        return taskMap.values().stream().toList();
    }
}
