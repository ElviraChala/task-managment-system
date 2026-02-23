package com.elya.taskmanagmentsytem.tasks;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    Long countByAssignedUserIdAndStatus(Long assignedUserId, TaskStatus status);

    @Query("""
            select count(t) > 5
                         from TaskEntity t
            where t.assignedUserId = :assignedUserId and
            t.status = :status
            """)
    boolean findUserIfHasMoreThanFiveTasks(@Param("assignedUserId") Long assignedUserId,
                                             @Param("status") TaskStatus status);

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

    @Query("""
        select t.id from TaskEntity t
        where t.creatorId = :creatorId and
        t.assignedUserId = :assignedUserId and
        t.status = :status and
        t.priority = :priority
""")
    List<TaskEntity> searchAllByFilter(@Param("creator_id") Long creatorId,
                                       @Param("assigned_user_id") Long assignedUserId,
                                       @Param("status") TaskStatus status,
                                       @Param("priority") TaskPriority priority,
                                       Pageable pageable);
}
