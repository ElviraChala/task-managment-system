package com.elya.taskmanagmentsytem.tasks;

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
    public ResponseEntity<List<Task>> searchAllByFilter(
            @RequestParam(name = "creatorId", required = false) Long creatorId,
            @RequestParam(name = "assignedUserId", required = false) Long assignedUserId,
            @RequestParam(name = "status", required = false) TaskStatus status,
            @RequestParam(name = "priority", required = false) TaskPriority priority,
            @RequestParam(name = "pageSize", required = false) int pageSize,
            @RequestParam(name = "pageNum", required = false) int pageNum
    ) {
        log.info("Call method getAllTasks");
        TaskSearchFilter filter = new TaskSearchFilter(creatorId, assignedUserId, status, priority, pageSize, pageNum);
        return ResponseEntity.ok(taskManagmentService.searchAllByFilter(filter));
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
