package com.ontrack.service;

import com.ontrack.model.Task;
import com.ontrack.model.Task.TaskStatus;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class FeedbackStatusManager {
    
    private static final long SLA_DAYS = 7;
    
    public boolean transitionStatus(Task task, TaskStatus newStatus) {
        if (task == null || newStatus == null) {
            return false;
        }
        
        TaskStatus currentStatus = task.getStatus();
        
        // Check if transition is valid
        if (!isValidTransition(currentStatus, newStatus)) {
            return false;
        }
        
        task.setStatus(newStatus);
        
        // Set feedback date when transitioning to FEEDBACK_READY
        if (newStatus == TaskStatus.FEEDBACK_READY && task.getFeedbackDate() == null) {
            task.setFeedbackDate(LocalDateTime.now());
        }
        
        return true;
    }
    
    public boolean isValidTransition(TaskStatus current, TaskStatus next) {
        if (current == null || next == null) {
            return false;
        }
        
        // COMPLETE is terminal - no transitions allowed
        if (current == TaskStatus.COMPLETE) {
            return false;
        }
        
        // Valid transitions
        switch (current) {
            case SUBMITTED:
                return next == TaskStatus.FEEDBACK_READY || next == TaskStatus.RESUBMIT;
            case FEEDBACK_READY:
                return next == TaskStatus.COMPLETE || next == TaskStatus.RESUBMIT;
            case RESUBMIT:
                return next == TaskStatus.SUBMITTED;
            default:
                return false;
        }
    }
    
    public boolean isFeedbackOverdue(Task task) {
        if (task == null || task.getSubmissionDate() == null) {
            return false;
        }
        
        // Only check if feedback hasn't been provided yet
        if (task.getStatus() == TaskStatus.FEEDBACK_READY || 
            task.getStatus() == TaskStatus.COMPLETE) {
            return false;
        }
        
        LocalDateTime deadline = task.getSubmissionDate().plusDays(SLA_DAYS);
        return LocalDateTime.now().isAfter(deadline);
    }
    
    public long getDaysUntilFeedbackDue(Task task) {
        if (task == null || task.getSubmissionDate() == null) {
            return 0;
        }
        
        LocalDateTime deadline = task.getSubmissionDate().plusDays(SLA_DAYS);
        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), deadline);
        
        return Math.max(0, daysRemaining);
    }
    
    public String getFeedbackStatusSummary(Task task) {
        if (task == null) {
            return "Invalid task";
        }
        
        switch (task.getStatus()) {
            case SUBMITTED:
                return "Awaiting feedback";
            case FEEDBACK_READY:
                return "Feedback available";
            case COMPLETE:
                return "Task completed";
            case RESUBMIT:
                return "Resubmission required";
            default:
                return "Unknown status";
        }
    }
}