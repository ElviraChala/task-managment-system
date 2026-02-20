package com.elya.taskmanagmentsytem.repository;

import com.elya.taskmanagmentsytem.TaskEntity;
import com.elya.taskmanagmentsytem.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    Long countByAssignedUserIdAndStatus(Long assignedUserId, TaskStatus status);

    @Modifying
    @Query("""
            update TaskEntity task
            set task.status =:status
            where task.id =:id
            """)
    void setStatus(@Param("id") Long id,
                   @Param("status") TaskStatus taskStatus);


    @Modifying
    @Query("""
            update TaskEntity task
            set task.doneDateTime =:done_data_time
            where task.id =:id
            """)
    void setDoneDateTime(@Param("id") Long id,
                         @Param("done_data_time") LocalDateTime doneDateTime);
}
