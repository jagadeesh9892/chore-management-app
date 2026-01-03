package com.choreapp.repository;

import com.choreapp.model.Chore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChoreRepository extends JpaRepository<Chore, Long> {
    List<Chore> findByAssigneeId(Long assigneeId);
    List<Chore> findByCreatedById(Long createdById);
    
    @Query("SELECT c FROM Chore c WHERE c.dueDateTime BETWEEN :start AND :end ORDER BY c.dueDateTime ASC")
    List<Chore> findChoresBetweenDates(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT c FROM Chore c WHERE c.assignee.id = :assigneeId AND c.dueDateTime BETWEEN :start AND :end ORDER BY c.dueDateTime ASC")
    List<Chore> findUserChoresBetweenDates(@Param("assigneeId") Long assigneeId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    List<Chore> findByParentChoreId(Long parentChoreId);
}
