package com.elya.taskmanagmentsytem.tasks;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskManagmentService {
    Logger log = LoggerFactory.getLogger(TaskManagmentService.class);
    private final TaskMapper taskMapper;
    private final TaskRepository taskRepository;

    public TaskManagmentService(TaskMapper taskMapper, TaskRepository taskRepository) {
        this.taskMapper = taskMapper;
        this.taskRepository = taskRepository;
    }

    public Task getTaskById(Long id) {
        TaskEntity foundTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Don't found task with id= " + id));
        return taskMapper.toDomain(foundTask);
    }

    public List<Task> searchAllByFilter(TaskSearchFilter filter) {
        int pageSize = filter.pageSize() != null ? filter.pageSize() : 10;
        int pageNum = filter.pageNum() != null ? filter.pageNum() : 10;
        Pageable pageable = Pageable.ofSize(pageSize).withPage(pageNum);

        List<TaskEntity> allEntities = taskRepository.searchAllByFilter(
                filter.creatorId(),
                filter.assignedUserId(),
                filter.status(),
                filter.priority(),
                pageable
        );
        return allEntities.stream().map(taskMapper::toDomain).toList();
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
                taskToCreate.priority(),
                null
        );

        TaskEntity savedEntity = taskRepository.save(entityToSave);
        return taskMapper.toDomain(savedEntity);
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
                taskToUpdate.priority(),
                taskToUpdate.doneDateTime()
        );

        TaskEntity updatedTask = taskRepository.save(taskToSave);
        return taskMapper.toDomain(updatedTask);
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

        validateUserTaskLimit(foundTask.getAssignedUserId());

        taskRepository.setStatus(foundTask.getAssignedUserId(), TaskStatus.IN_PROGRESS);
        log.info("Successfully changed task status to IN_PROGRESS: id={}", id);
        return taskMapper.toDomain(foundTask);
    }

    private void validateUserTaskLimit(Long userId) {
        boolean isLimitTasks = taskRepository.findUserIfHasMoreThanFiveTasks(userId, TaskStatus.IN_PROGRESS);
        if (isLimitTasks) {
            throw new IllegalStateException("User with id= " + userId + " already has 5 active tasks in progress.");
        }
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
        return taskMapper.toDomain(foundTask);
    }
}
