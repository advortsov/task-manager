package com.advortsov.taskmanager.repository;

import com.advortsov.taskmanager.entity.Task;
import com.advortsov.taskmanager.enums.TaskStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByUserId(Long userId, Pageable pageable);

    Page<Task> findByStatus(TaskStatus status, Pageable pageable);

    @Query("SELECT t FROM Task t JOIN t.categories c WHERE c.id = :categoryId")
    Page<Task> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE " +
            "(:userId IS NULL OR t.user.id = :userId) AND " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:categoryId IS NULL OR EXISTS (SELECT 1 FROM t.categories c WHERE c.id = :categoryId))")
    Page<Task> findWithFilters(
            @Param("userId") Long userId,
            @Param("status") TaskStatus status,
            @Param("categoryId") Long categoryId,
            Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.dueDate < :date AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasks(@Param("date") LocalDateTime date);

    Page<Task> findAllByOrderByCreatedAtDesc(Pageable pageable);
}