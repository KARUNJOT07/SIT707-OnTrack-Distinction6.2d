package com.ontrack.model;

import java.time.LocalDateTime;

public class Task {
    private String taskId;
    private String studentId;
    private String title;
    private LocalDateTime submissionDate;
    private long fileSizeBytes;
    private TaskStatus status;
    private double score;
    private LocalDateTime feedbackDate;
    
    public enum TaskStatus {
        SUBMITTED,
        FEEDBACK_READY,
        COMPLETE,
        RESUBMIT
    }
    
    public Task(String taskId, String studentId, String title, 
                LocalDateTime submissionDate, long fileSizeBytes) {
        this.taskId = taskId;
        this.studentId = studentId;
        this.title = title;
        this.submissionDate = submissionDate;
        this.fileSizeBytes = fileSizeBytes;
        this.status = TaskStatus.SUBMITTED;
        this.score = 0.0;
    }
    
    // Getters and Setters
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { 
        this.submissionDate = submissionDate; 
    }
    
    public long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(long fileSizeBytes) { 
        this.fileSizeBytes = fileSizeBytes; 
    }
    
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    
    public LocalDateTime getFeedbackDate() { return feedbackDate; }
    public void setFeedbackDate(LocalDateTime feedbackDate) { 
        this.feedbackDate = feedbackDate; 
    }
}