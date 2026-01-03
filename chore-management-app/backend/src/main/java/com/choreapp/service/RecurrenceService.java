package com.choreapp.service;

import com.choreapp.model.Chore;
import com.choreapp.repository.ChoreRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecurrenceService {

    private final ChoreRepository choreRepository;

    public RecurrenceService(ChoreRepository choreRepository) {
        this.choreRepository = choreRepository;
    }

    public void createNextOccurrence(Chore completedChore) {
        if (completedChore.getRecurrenceType() == null) {
            return;
        }

        if (completedChore.getRecurrenceEndDate() != null 
            && completedChore.getDueDateTime().isAfter(completedChore.getRecurrenceEndDate())) {
            return; // Recurrence has ended
        }

        LocalDateTime nextDueDate = calculateNextDueDate(completedChore);

        if (nextDueDate != null && (completedChore.getRecurrenceEndDate() == null 
            || nextDueDate.isBefore(completedChore.getRecurrenceEndDate()))) {

            Chore nextChore = new Chore();
            nextChore.setTitle(completedChore.getTitle());
            nextChore.setDescription(completedChore.getDescription());
            nextChore.setDueDateTime(nextDueDate);
            nextChore.setPriority(completedChore.getPriority());
            nextChore.setAssignee(completedChore.getAssignee());
            nextChore.setCreatedBy(completedChore.getCreatedBy());
            nextChore.setStatus(Chore.ChoreStatus.PENDING);
            nextChore.setRecurrenceType(completedChore.getRecurrenceType());
            nextChore.setRecurrenceInterval(completedChore.getRecurrenceInterval());
            nextChore.setRecurrenceDays(completedChore.getRecurrenceDays());
            nextChore.setRecurrenceEndDate(completedChore.getRecurrenceEndDate());
            nextChore.setParentChoreId(completedChore.getParentChoreId() != null ? 
                    completedChore.getParentChoreId() : completedChore.getId());

            choreRepository.save(nextChore);
        }
    }

    private LocalDateTime calculateNextDueDate(Chore chore) {
        LocalDateTime currentDueDate = chore.getDueDateTime();

        switch (chore.getRecurrenceType()) {
            case DAILY:
                return currentDueDate.plusDays(chore.getRecurrenceInterval() != null ? 
                        chore.getRecurrenceInterval() : 1);

            case WEEKLY:
                int interval = chore.getRecurrenceInterval() != null ? chore.getRecurrenceInterval() : 1;
                LocalDateTime nextWeek = currentDueDate.plusWeeks(interval);

                if (chore.getRecurrenceDays() != null) {
                    return adjustToRecurrenceDays(nextWeek, chore.getRecurrenceDays());
                }
                return nextWeek;

            case MONTHLY:
                return currentDueDate.plusMonths(chore.getRecurrenceInterval() != null ? 
                        chore.getRecurrenceInterval() : 1);

            case CUSTOM:
                return currentDueDate.plusDays(chore.getRecurrenceInterval() != null ? 
                        chore.getRecurrenceInterval() : 1);

            default:
                return null;
        }
    }

    private LocalDateTime adjustToRecurrenceDays(LocalDateTime dateTime, String recurrenceDays) {
        List<DayOfWeek> allowedDays = Arrays.stream(recurrenceDays.split(","))
                .map(String::trim)
                .map(this::parseDayOfWeek)
                .collect(Collectors.toList());

        LocalDateTime current = dateTime.truncatedTo(ChronoUnit.DAYS);
        while (!allowedDays.contains(current.getDayOfWeek())) {
            current = current.plusDays(1);
        }

        return current.withHour(dateTime.getHour())
                .withMinute(dateTime.getMinute())
                .withSecond(dateTime.getSecond());
    }

    private DayOfWeek parseDayOfWeek(String day) {
        return DayOfWeek.valueOf(day.toUpperCase());
    }

    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void updateOverdueChores() {
        LocalDateTime now = LocalDateTime.now();
        choreRepository.findAll().forEach(chore -> {
            if (chore.getStatus() == Chore.ChoreStatus.PENDING && chore.getDueDateTime().isBefore(now)) {
                chore.setStatus(Chore.ChoreStatus.OVERDUE);
                choreRepository.save(chore);
            }
        });
    }
}
