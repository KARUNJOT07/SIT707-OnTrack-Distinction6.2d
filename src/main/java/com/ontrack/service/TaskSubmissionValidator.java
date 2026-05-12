package com.ontrack.service;

import com.ontrack.model.Task;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class TaskSubmissionValidator {
    
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^s\\d{8}$");
    private static final long MIN_FILE_SIZE = 1024;        // 1 KB
    private static final long MAX_FILE_SIZE = 10485760;    // 10 MB
    
    public boolean validateSubmission(Task task) {
        if (task == null) {
            return false;
        }
        
        return validateStudentId(task.getStudentId()) &&
               validateTitle(task.getTitle()) &&
               validateSubmissionDate(task.getSubmissionDate()) &&
               validateFileSize(task.getFileSizeBytes());
    }
    
    public boolean validateStudentId(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return false;
        }
        return STUDENT_ID_PATTERN.matcher(studentId).matches();
    }
    
    public boolean validateTitle(String title) {
        return title != null && !title.trim().isEmpty();
    }
    
    public boolean validateSubmissionDate(LocalDateTime submissionDate) {
        if (submissionDate == null) {
            return false;
        }
        return !submissionDate.isAfter(LocalDateTime.now());
    }
    
    public boolean validateFileSize(long fileSizeBytes) {
        return fileSizeBytes >= MIN_FILE_SIZE && fileSizeBytes <= MAX_FILE_SIZE;
    }
    
    public String getValidationError(Task task) {
        if (task == null) {
            return "Task cannot be null";
        }
        
        if (!validateStudentId(task.getStudentId())) {
            return "Invalid student ID format. Expected: s########";
        }
        
        if (!validateTitle(task.getTitle())) {
            return "Task title cannot be empty";
        }
        
        if (!validateSubmissionDate(task.getSubmissionDate())) {
            return "Submission date cannot be in the future";
        }
        
        if (!validateFileSize(task.getFileSizeBytes())) {
            return "File size must be between 1KB and 10MB";
        }
        
        return null;
    }
}