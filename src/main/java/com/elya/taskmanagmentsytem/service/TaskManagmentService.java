package com.elya.taskmanagmentsytem.service;

import com.elya.taskmanagmentsytem.Task;
import com.elya.taskmanagmentsytem.TaskEntity;
import com.elya.taskmanagmentsytem.TaskStatus;
import com.elya.taskmanagmentsytem.repository.TaskRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskManagmentService {
    Logger log = LoggerFactory.getLogger(TaskManagmentService.class);
    private final TaskRepository taskRepository;

    public TaskManagmentService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task getTaskById(Long id) {
        TaskEntity foundTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Don't found task with id= " + id));
        return toDomainTask(foundTask);
    }

    public List<Task> findAllTasks() {
        List<TaskEntity> allEntities = taskRepository.findAll();
        return allEntities.stream().map(this::toDomainTask).toList();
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

        TaskEntity entityToSave = new TaskEntity(
                null,
                taskToCreate.creatorId(),
                taskToCreate.assignedUserId(),
                TaskStatus.CREATED,
                LocalDateTime.now(),
                taskToCreate.deadlineDate(),
                taskToCreate.priority()
        );

        TaskEntity savedEntity = taskRepository.save(entityToSave);
        return toDomainTask(savedEntity);
    }

    public Task updateTask(Long id, Task taskToUpdate) {
        TaskEntity taskEntity = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Don't found task with id = " + id));

        if (!canBeChangedByStatus(taskEntity, taskToUpdate)) {
            throw new IllegalArgumentException("Cannot modify task: status = " + taskEntity.getStatus());
        }

        TaskEntity taskToSave = new TaskEntity(
                taskEntity.getId(),
                taskToUpdate.creatorId(),
                taskToUpdate.assignedUserId(),
                taskToUpdate.status(),
                taskEntity.getCreateDateTime(),
                taskToUpdate.deadlineDate(),
                taskToUpdate.priority()
        );

        TaskEntity updatedTask = taskRepository.save(taskToSave);
        return toDomainTask(updatedTask);
    }

    private boolean canBeChangedByStatus(TaskEntity currentTask, Task updatedTask) {
        if (!currentTask.getStatus().equals(TaskStatus.DONE)) {
            return true;
        }
        return updatedTask.status().equals(TaskStatus.IN_PROGRESS);
    }

    public void deleteTask(Long id) {
        TaskEntity task = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task not found with id: " + id));

        taskRepository.delete(task);
    }

    @Transactional
    public Task startTask(Long id) {
        TaskEntity foundTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Don't fount task with id= " + id));

        if (foundTask.getAssignedUserId() == null) {
            throw new IllegalArgumentException("Task must have an assigned user to start it.");
        }

        Long activeUserTasks = taskRepository.countByAssignedUserIdAndStatus(foundTask.getAssignedUserId(), TaskStatus.IN_PROGRESS);
        if (activeUserTasks >= 5) {
            throw new IllegalStateException("User already has 5 active tasks in progress.");
        }

        taskRepository.setStatus(foundTask.getAssignedUserId(), TaskStatus.IN_PROGRESS);
        log.info("Successfully changed task status to IN_PROGRESS: id={}", id);
        return toDomainTask(foundTask);
    }

    @Transactional
    public Task completeTask(Long id) {
        TaskEntity foundTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task with id = " + id));

        if (foundTask.getAssignedUserId() == null) {
            throw new IllegalArgumentException("Cannot be completed, because assigned user is empty");
        }

        if (foundTask.getDeadlineDate() == null) {
            throw new IllegalArgumentException("Cannot be completed, because deadline date is empty");
        }

        taskRepository.setStatus(foundTask.getId(), TaskStatus.DONE);
        taskRepository.setDoneDateTime(foundTask.getId(), LocalDateTime.now());
        log.info("Successfully completed task with id = {}", id);
        return toDomainTask(foundTask);
    }

    private Task toDomainTask(TaskEntity taskEntity) {
        return new Task(
                taskEntity.getId(),
                taskEntity.getCreatorId(),
                taskEntity.getAssignedUserId(),
                taskEntity.getStatus(),
                taskEntity.getCreateDateTime(),
                taskEntity.getDeadlineDate(),
                taskEntity.getPriority(),
                taskEntity.getDoneDateTime()
        );
    }
}
