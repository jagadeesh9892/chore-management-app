package com.choreapp.service;

import com.choreapp.dto.ChoreDTO;
import com.choreapp.model.Chore;
import com.choreapp.model.User;
import com.choreapp.repository.ChoreRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChoreService {

    private final ChoreRepository choreRepository;
    private final UserService userService;
    private final RecurrenceService recurrenceService;

    public ChoreService(ChoreRepository choreRepository, UserService userService, RecurrenceService recurrenceService) {
        this.choreRepository = choreRepository;
        this.userService = userService;
        this.recurrenceService = recurrenceService;
    }

    public ChoreDTO createChore(String title, String description, LocalDateTime dueDateTime,
                               Chore.Priority priority, Long assigneeId, Long createdById,
                               Chore.RecurrenceType recurrenceType, Integer recurrenceInterval,
                               String recurrenceDays, LocalDateTime recurrenceEndDate) {

        User assignee = userService.getUserEntityById(assigneeId);
        User createdBy = userService.getUserEntityById(createdById);

        Chore chore = new Chore();
        chore.setTitle(title);
        chore.setDescription(description);
        chore.setDueDateTime(dueDateTime);
        chore.setPriority(priority);
        chore.setAssignee(assignee);
        chore.setCreatedBy(createdBy);
        chore.setStatus(Chore.ChoreStatus.PENDING);
        chore.setRecurrenceType(recurrenceType);
        chore.setRecurrenceInterval(recurrenceInterval);
        chore.setRecurrenceDays(recurrenceDays);
        chore.setRecurrenceEndDate(recurrenceEndDate);

        Chore savedChore = choreRepository.save(chore);
        return ChoreDTO.fromEntity(savedChore);
    }

    public ChoreDTO getChoreById(Long id) {
        Chore chore = choreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chore not found"));
        return ChoreDTO.fromEntity(chore);
    }

    public List<ChoreDTO> getAllChores() {
        return choreRepository.findAll().stream()
                .map(ChoreDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ChoreDTO> getChoresByAssignee(Long assigneeId) {
        return choreRepository.findByAssigneeId(assigneeId).stream()
                .map(ChoreDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ChoreDTO> getChoresForMonth(YearMonth yearMonth) {
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        return choreRepository.findChoresBetweenDates(startOfMonth, endOfMonth).stream()
                .map(ChoreDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ChoreDTO> getChoresForUserMonth(Long userId, YearMonth yearMonth) {
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        return choreRepository.findUserChoresBetweenDates(userId, startOfMonth, endOfMonth).stream()
                .map(ChoreDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ChoreDTO> getChoresForWeek(LocalDateTime weekStart) {
        LocalDateTime weekEnd = weekStart.plusDays(7).withHour(23).withMinute(59).withSecond(59);

        return choreRepository.findChoresBetweenDates(weekStart, weekEnd).stream()
                .map(ChoreDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public ChoreDTO updateChore(Long id, String title, String description, LocalDateTime dueDateTime,
                               Chore.Priority priority, Chore.ChoreStatus status, Long assigneeId) {

        Chore chore = choreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chore not found"));

        chore.setTitle(title);
        chore.setDescription(description);
        chore.setDueDateTime(dueDateTime);
        chore.setPriority(priority);
        chore.setStatus(status);
        chore.setAssignee(userService.getUserEntityById(assigneeId));

        Chore updatedChore = choreRepository.save(chore);
        return ChoreDTO.fromEntity(updatedChore);
    }

    public ChoreDTO updateChoreStatus(Long id, Chore.ChoreStatus status) {
        Chore chore = choreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chore not found"));

        chore.setStatus(status);
        Chore updatedChore = choreRepository.save(chore);

        // If completed and has recurrence, create next occurrence
        if (status == Chore.ChoreStatus.COMPLETED && chore.getRecurrenceType() != null) {
            recurrenceService.createNextOccurrence(chore);
        }

        return ChoreDTO.fromEntity(updatedChore);
    }

    public void deleteChore(Long id) {
        choreRepository.deleteById(id);
    }

    public void deleteChoreAndFutureCycle(Long id) {
        Chore chore = choreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chore not found"));

        Long parentId = chore.getParentChoreId() != null ? chore.getParentChoreId() : id;

        choreRepository.deleteById(id);
        choreRepository.findByParentChoreId(parentId).forEach(c -> choreRepository.deleteById(c.getId()));
        choreRepository.findById(parentId).ifPresent(choreRepository::delete);
    }
}
