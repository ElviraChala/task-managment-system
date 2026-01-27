package com.elya.taskmanagmentsytem.controller;

import com.elya.taskmanagmentsytem.Task;
import com.elya.taskmanagmentsytem.service.TaskManagmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TaskManagmentController {
    private static final Logger log = LoggerFactory.getLogger(TaskManagmentController.class);
    public final TaskManagmentService taskManagmentService;

    public TaskManagmentController(TaskManagmentService taskManagmentService) {
        this.taskManagmentService = taskManagmentService;
    }

    @GetMapping("/tasks/{id}")
    public Task getTaskById(@PathVariable Long id) {
        log.info("Call method getTaskById with id={}", id);
        return taskManagmentService.getTaskById(id);
    }

    @GetMapping("/tasks")
    public List<Task> getAllTasks() {
        log.info("Call method getAllTasks");
        return taskManagmentService.findAllTasks();
    }
}
