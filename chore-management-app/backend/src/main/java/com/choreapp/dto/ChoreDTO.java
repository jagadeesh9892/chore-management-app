package com.choreapp.dto;

import com.choreapp.model.Chore;

import java.time.LocalDateTime;

public class ChoreDTO {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime dueDateTime;
    private Chore.ChoreStatus status;
    private Chore.Priority priority;
    private UserDTO assignee;
    private UserDTO createdBy;
    private Chore.RecurrenceType recurrenceType;
    private Integer recurrenceInterval;
    private String recurrenceDays;
    private LocalDateTime recurrenceEndDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ChoreDTO() {}

    public ChoreDTO(Long id, String title, String description, LocalDateTime dueDateTime,
                    Chore.ChoreStatus status, Chore.Priority priority, UserDTO assignee,
                    UserDTO createdBy, Chore.RecurrenceType recurrenceType,
                    Integer recurrenceInterval, String recurrenceDays,
                    LocalDateTime recurrenceEndDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDateTime = dueDateTime;
        this.status = status;
        this.priority = priority;
        this.assignee = assignee;
        this.createdBy = createdBy;
        this.recurrenceType = recurrenceType;
        this.recurrenceInterval = recurrenceInterval;
        this.recurrenceDays = recurrenceDays;
        this.recurrenceEndDate = recurrenceEndDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ChoreDTO fromEntity(Chore chore) {
        ChoreDTO dto = new ChoreDTO();
        dto.setId(chore.getId());
        dto.setTitle(chore.getTitle());
        dto.setDescription(chore.getDescription());
        dto.setDueDateTime(chore.getDueDateTime());
        dto.setStatus(chore.getStatus());
        dto.setPriority(chore.getPriority());
        dto.setAssignee(UserDTO.fromEntity(chore.getAssignee()));
        dto.setCreatedBy(UserDTO.fromEntity(chore.getCreatedBy()));
        dto.setRecurrenceType(chore.getRecurrenceType());
        dto.setRecurrenceInterval(chore.getRecurrenceInterval());
        dto.setRecurrenceDays(chore.getRecurrenceDays());
        dto.setRecurrenceEndDate(chore.getRecurrenceEndDate());
        dto.setCreatedAt(chore.getCreatedAt());
        dto.setUpdatedAt(chore.getUpdatedAt());
        return dto;
    }

    // Getters
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDueDateTime() { return dueDateTime; }
    public Chore.ChoreStatus getStatus() { return status; }
    public Chore.Priority getPriority() { return priority; }
    public UserDTO getAssignee() { return assignee; }
    public UserDTO getCreatedBy() { return createdBy; }
    public Chore.RecurrenceType getRecurrenceType() { return recurrenceType; }
    public Integer getRecurrenceInterval() { return recurrenceInterval; }
    public String getRecurrenceDays() { return recurrenceDays; }
    public LocalDateTime getRecurrenceEndDate() { return recurrenceEndDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDueDateTime(LocalDateTime dueDateTime) { this.dueDateTime = dueDateTime; }
    public void setStatus(Chore.ChoreStatus status) { this.status = status; }
    public void setPriority(Chore.Priority priority) { this.priority = priority; }
    public void setAssignee(UserDTO assignee) { this.assignee = assignee; }
    public void setCreatedBy(UserDTO createdBy) { this.createdBy = createdBy; }
    public void setRecurrenceType(Chore.RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; }
    public void setRecurrenceInterval(Integer recurrenceInterval) { this.recurrenceInterval = recurrenceInterval; }
    public void setRecurrenceDays(String recurrenceDays) { this.recurrenceDays = recurrenceDays; }
    public void setRecurrenceEndDate(LocalDateTime recurrenceEndDate) { this.recurrenceEndDate = recurrenceEndDate; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
