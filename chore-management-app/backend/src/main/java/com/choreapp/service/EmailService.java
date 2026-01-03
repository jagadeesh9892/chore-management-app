package com.choreapp.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendChoreAssignmentEmail(String toEmail, String choreTitle, String assigneeName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("New Chore Assignment: " + choreTitle);
            message.setText("Hi " + assigneeName + ",\n\n" +
                    "You have been assigned a new chore: " + choreTitle + "\n\n" +
                    "Please log in to the Chore Management App to view details.\n\n" +
                    "Best regards,\n" +
                    "Chore Management Team");

            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't fail the operation
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    @Async
    public void sendChoreReminderEmail(String toEmail, String choreTitle, String dueDateTime) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Chore Reminder: " + choreTitle);
            message.setText("Hi,\n\n" +
                    "This is a reminder about your chore: " + choreTitle + "\n" +
                    "Due: " + dueDateTime + "\n\n" +
                    "Please complete it on time.\n\n" +
                    "Best regards,\n" +
                    "Chore Management Team");

            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }
}
