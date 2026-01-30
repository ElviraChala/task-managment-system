package com.elya.taskmanagmentsytem.controller;

import com.elya.taskmanagmentsytem.Task;
import com.elya.taskmanagmentsytem.service.TaskManagmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/tasks")
public class TaskManagmentController {
    private static final Logger log = LoggerFactory.getLogger(TaskManagmentController.class);
    public final TaskManagmentService taskManagmentService;

    public TaskManagmentController(TaskManagmentService taskManagmentService) {
        this.taskManagmentService = taskManagmentService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        log.info("Call method getTaskById with id={}", id);
        try {
            return ResponseEntity.status(HttpStatus.OK).body(taskManagmentService.getTaskById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(taskManagmentService.getTaskById(id));
        }
    }

    @GetMapping()
    public ResponseEntity<List<Task>> getAllTasks() {
        log.info("Call method getAllTasks");
        return ResponseEntity.ok(taskManagmentService.findAllTasks());
    }

    @PostMapping()
    public ResponseEntity<Task> createTask(@RequestBody Task taskToCreate) {
        log.info("Call method createTask");
        return ResponseEntity.status(HttpStatus.CREATED).body(taskManagmentService.createTask(taskToCreate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id,
                                           @RequestBody Task taskToUpdate) {
        log.info("Call method updateTask id={} task={}", id, taskToUpdate);
        try {
            return ResponseEntity.status(HttpStatus.OK).body(taskManagmentService.updateTask(id, taskToUpdate));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(taskManagmentService.updateTask(id, taskToUpdate));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        log.info("Call method deleteTask id= {}", id);
        try {
            taskManagmentService.deleteTask(id);
            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Task> startTask(@PathVariable Long id) {
        Task updatedTask = taskManagmentService.startTask(id);
        return ResponseEntity.ok(updatedTask);
    }
}
