package com.ontrack.service;

import com.ontrack.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class TaskSubmissionValidatorTest {
    
    private TaskSubmissionValidator validator;
    private LocalDateTime now;
    
    @BeforeEach
    public void setUp() {
        validator = new TaskSubmissionValidator();
        now = LocalDateTime.now();
    }
    
    // ========== RIGHT - Right Results ==========
    
    @Test
    public void testValidSubmission() {
        Task task = new Task("T001", "s12345678", "Assignment 1", now, 5000);
        assertTrue(validator.validateSubmission(task));
    }
    
    @Test
    public void testValidStudentId() {
        assertTrue(validator.validateStudentId("s12345678"));
        assertTrue(validator.validateStudentId("s00000000"));
        assertTrue(validator.validateStudentId("s99999999"));
    }
    
    @Test
    public void testValidTitle() {
        assertTrue(validator.validateTitle("Assignment 1"));
        assertTrue(validator.validateTitle("Task"));
    }
    
    @Test
    public void testValidDate() {
        assertTrue(validator.validateSubmissionDate(now));
        assertTrue(validator.validateSubmissionDate(now.minusDays(1)));
    }
    
    @Test
    public void testValidFileSize() {
        assertTrue(validator.validateFileSize(1024));      // 1 KB
        assertTrue(validator.validateFileSize(5000000));   // 5 MB
        assertTrue(validator.validateFileSize(10485760));  // 10 MB
    }
    
    // ========== BOUNDARY - Boundary Conditions ==========
    
    // Conformance
    @Test
    public void testStudentIdConformance() {
        assertTrue(validator.validateStudentId("s12345678"));
        assertFalse(validator.validateStudentId("S12345678"));  // uppercase
        assertFalse(validator.validateStudentId("12345678"));   // no 's'
        assertFalse(validator.validateStudentId("s1234567"));   // too short
        assertFalse(validator.validateStudentId("s123456789")); // too long
    }
    
    // Range - File Size
    @Test
    public void testFileSizeBoundaries() {
        assertFalse(validator.validateFileSize(1023));     // Below min
        assertTrue(validator.validateFileSize(1024));      // Min (1 KB)
        assertTrue(validator.validateFileSize(1025));      // Just above min
        
        assertTrue(validator.validateFileSize(10485759));  // Just below max
        assertTrue(validator.validateFileSize(10485760));  // Max (10 MB)
        assertFalse(validator.validateFileSize(10485761)); // Above max
    }
    
    // Reference - Null checks
    @Test
    public void testNullTask() {
        assertFalse(validator.validateSubmission(null));
    }
    
    @Test
    public void testNullStudentId() {
        assertFalse(validator.validateStudentId(null));
        assertFalse(validator.validateStudentId(""));
    }
    
    @Test
    public void testNullTitle() {
        assertFalse(validator.validateTitle(null));
        assertFalse(validator.validateTitle(""));
        assertFalse(validator.validateTitle("   "));
    }
    
    @Test
    public void testNullDate() {
        assertFalse(validator.validateSubmissionDate(null));
    }
    
    // Existence
    @Test
    public void testEmptyValues() {
        assertFalse(validator.validateStudentId(""));
        assertFalse(validator.validateTitle(""));
        assertFalse(validator.validateTitle("   "));
    }
    
    // Cardinality
    @Test
    public void testStudentIdCardinality() {
        assertTrue(validator.validateStudentId("s12345678"));   // Exactly 9 chars
        assertFalse(validator.validateStudentId("s1234567"));   // 8 chars
        assertFalse(validator.validateStudentId("s123456789")); // 10 chars
    }
    
    // Time - Date boundaries
    @Test
    public void testSubmissionDateBoundaries() {
        assertTrue(validator.validateSubmissionDate(now));
        assertTrue(validator.validateSubmissionDate(now.minusSeconds(1)));
        assertFalse(validator.validateSubmissionDate(now.plusSeconds(1)));
        assertFalse(validator.validateSubmissionDate(now.plusDays(1)));
    }
    
    // ========== INVERSE - Inverse Relationships ==========
    
    @Test
    public void testInverseValidation() {
        Task validTask = new Task("T001", "s12345678", "Assignment", now, 5000);
        assertTrue(validator.validateSubmission(validTask));
        assertNull(validator.getValidationError(validTask));
    }
    
    @Test
    public void testInverseInvalidStudentId() {
        Task task = new Task("T001", "invalid", "Assignment", now, 5000);
        assertFalse(validator.validateSubmission(task));
        assertNotNull(validator.getValidationError(task));
        assertTrue(validator.getValidationError(task).contains("student ID"));
    }
    
    // ========== CROSS-CHECK - Alternative Methods ==========
    
    @Test
    public void testCrossCheckStudentId() {
        String studentId = "s12345678";
        
        // Method 1: Direct validation
        boolean result1 = validator.validateStudentId(studentId);
        
        // Method 2: Regex check
        boolean result2 = studentId.matches("^s\\d{8}$");
        
        assertEquals(result1, result2);
    }
    
    @Test
    public void testCrossCheckFileSize() {
        long fileSize = 5000;
        
        // Method 1: Validator
        boolean result1 = validator.validateFileSize(fileSize);
        
        // Method 2: Manual check
        boolean result2 = (fileSize >= 1024 && fileSize <= 10485760);
        
        assertEquals(result1, result2);
    }
    
    // ========== ERROR - Error Conditions ==========
    
    @Test
    public void testInvalidStudentIdFormats() {
        assertFalse(validator.validateStudentId("x12345678"));
        assertFalse(validator.validateStudentId("s1234567a"));
        assertFalse(validator.validateStudentId("student123"));
        assertFalse(validator.validateStudentId("S12345678"));
    }
    
    @Test
    public void testFileSizeErrors() {
        assertFalse(validator.validateFileSize(0));
        assertFalse(validator.validateFileSize(-1000));
        assertFalse(validator.validateFileSize(100000000)); // 100 MB
    }
    
    @Test
    public void testFutureDateError() {
        assertFalse(validator.validateSubmissionDate(now.plusDays(1)));
        assertFalse(validator.validateSubmissionDate(now.plusMonths(1)));
    }
    
    @Test
    public void testGetValidationErrorMessages() {
        Task task1 = new Task("T001", "invalid", "Title", now, 5000);
        assertTrue(validator.getValidationError(task1).contains("student ID"));
        
        Task task2 = new Task("T002", "s12345678", "", now, 5000);
        assertTrue(validator.getValidationError(task2).contains("title"));
        
        Task task3 = new Task("T003", "s12345678", "Title", now.plusDays(1), 5000);
        assertTrue(validator.getValidationError(task3).contains("future"));
        
        Task task4 = new Task("T004", "s12345678", "Title", now, 500);
        assertTrue(validator.getValidationError(task4).contains("File size"));
    }
    
    // ========== PERFORMANCE - Performance Checks ==========
    
    @Test
    public void testValidationPerformance() {
        long startTime = System.nanoTime();
        
        for (int i = 0; i < 1000; i++) {
            Task task = new Task("T" + i, "s12345678", "Task " + i, now, 5000);
            validator.validateSubmission(task);
        }
        
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;
        
        assertTrue(durationMs < 1000, "1000 validations should complete in under 1 second");
    }
}