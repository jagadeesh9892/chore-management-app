package com.choreapp.controller;

import com.choreapp.dto.ChoreDTO;
import com.choreapp.model.Chore;
import com.choreapp.service.ChoreService;
import com.choreapp.service.EmailService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chores")
public class ChoreController {

    private final ChoreService choreService;
    private final EmailService emailService;

    public ChoreController(ChoreService choreService, EmailService emailService) {
        this.choreService = choreService;
        this.emailService = emailService;
    }

    @PostMapping
    public ResponseEntity<ChoreDTO> createChore(@RequestBody Map<String, Object> request) {
        String title = (String) request.get("title");
        String description = (String) request.get("description");
        LocalDateTime dueDateTime = LocalDateTime.parse((String) request.get("dueDateTime"));
        String priority = (String) request.get("priority");
        Long assigneeId = ((Number) request.get("assigneeId")).longValue();
        Long createdById = ((Number) request.get("createdById")).longValue();
        String recurrenceType = (String) request.get("recurrenceType");
        Integer recurrenceInterval = request.get("recurrenceInterval") != null ? 
                ((Number) request.get("recurrenceInterval")).intValue() : null;
        String recurrenceDays = (String) request.get("recurrenceDays");
        String recurrenceEndDateStr = (String) request.get("recurrenceEndDate");
        LocalDateTime recurrenceEndDate = recurrenceEndDateStr != null ? 
                LocalDateTime.parse(recurrenceEndDateStr) : null;

        ChoreDTO chore = choreService.createChore(
                title, description, dueDateTime,
                Chore.Priority.valueOf(priority), assigneeId, createdById,
                recurrenceType != null ? Chore.RecurrenceType.valueOf(recurrenceType) : null,
                recurrenceInterval, recurrenceDays, recurrenceEndDate
        );

        // Send assignment email
        emailService.sendChoreAssignmentEmail(
                choreService.getAllChores().stream()
                        .filter(c -> c.getId().equals(chore.getId()))
                        .findFirst()
                        .orElse(chore).getAssignee().getEmail(),
                chore.getTitle(),
                chore.getAssignee().getFirstName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(chore);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChoreDTO> getChore(@PathVariable Long id) {
        return ResponseEntity.ok(choreService.getChoreById(id));
    }

    @GetMapping
    public ResponseEntity<List<ChoreDTO>> getAllChores() {
        return ResponseEntity.ok(choreService.getAllChores());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ChoreDTO>> getUserChores(@PathVariable Long userId) {
        return ResponseEntity.ok(choreService.getChoresByAssignee(userId));
    }

    @GetMapping("/month/{yearMonth}")
    public ResponseEntity<List<ChoreDTO>> getChoresForMonth(@PathVariable String yearMonth) {
        YearMonth month = YearMonth.parse(yearMonth);
        return ResponseEntity.ok(choreService.getChoresForMonth(month));
    }

    @GetMapping("/user/{userId}/month/{yearMonth}")
    public ResponseEntity<List<ChoreDTO>> getUserChoresForMonth(@PathVariable Long userId, @PathVariable String yearMonth) {
        YearMonth month = YearMonth.parse(yearMonth);
        return ResponseEntity.ok(choreService.getChoresForUserMonth(userId, month));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChoreDTO> updateChore(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        String title = (String) request.get("title");
        String description = (String) request.get("description");
        LocalDateTime dueDateTime = LocalDateTime.parse((String) request.get("dueDateTime"));
        String priority = (String) request.get("priority");
        String status = (String) request.get("status");
        Long assigneeId = ((Number) request.get("assigneeId")).longValue();

        ChoreDTO chore = choreService.updateChore(
                id, title, description, dueDateTime,
                Chore.Priority.valueOf(priority),
                Chore.ChoreStatus.valueOf(status),
                assigneeId
        );

        return ResponseEntity.ok(chore);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ChoreDTO> updateChoreStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        String status = request.get("status");
        ChoreDTO chore = choreService.updateChoreStatus(id, Chore.ChoreStatus.valueOf(status));

        return ResponseEntity.ok(chore);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChore(@PathVariable Long id) {
        choreService.deleteChore(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/recursive")
    public ResponseEntity<Void> deleteChoreRecursive(@PathVariable Long id) {
        choreService.deleteChoreAndFutureCycle(id);
        return ResponseEntity.noContent().build();
    }
}
