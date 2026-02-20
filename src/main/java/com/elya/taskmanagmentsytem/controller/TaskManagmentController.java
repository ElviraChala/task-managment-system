package com.elya.taskmanagmentsytem.controller;

import com.elya.taskmanagmentsytem.Task;
import com.elya.taskmanagmentsytem.service.TaskManagmentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
        return ResponseEntity.ok().body(taskManagmentService.getTaskById(id));
    }

    @GetMapping()
    public ResponseEntity<List<Task>> getAllTasks() {
        log.info("Call method getAllTasks");
        return ResponseEntity.ok(taskManagmentService.findAllTasks());
    }

    @PostMapping()
    public ResponseEntity<Task> createTask(@RequestBody @Valid Task taskToCreate) {
        log.info("Call method createTask");
        return ResponseEntity.ok().body(taskManagmentService.createTask(taskToCreate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id,
                                           @RequestBody @Valid Task taskToUpdate) {
        log.info("Call method updateTask id={} task={}", id, taskToUpdate);
        Task updated = taskManagmentService.updateTask(id, taskToUpdate);
        return ResponseEntity.ok().body(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        log.info("Call method deleteTask id= {}", id);
        taskManagmentService.deleteTask(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Task> startTask(@PathVariable Long id) {
        Task updatedTask = taskManagmentService.startTask(id);
        return ResponseEntity.ok(updatedTask);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Task> completeTask(@PathVariable Long id){
        Task updatedTask = taskManagmentService.completeTask(id);
        return ResponseEntity.ok(updatedTask);
    }
}
