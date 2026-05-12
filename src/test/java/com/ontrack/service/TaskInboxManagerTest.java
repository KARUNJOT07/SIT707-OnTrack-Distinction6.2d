package com.ontrack.service;

import com.ontrack.model.Task;
import com.ontrack.model.Task.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

// ========== TASK INBOX MANAGER TESTS ==========
public class TaskInboxManagerTest {
    
    private TaskInboxManager manager;
    private List<Task> testTasks;
    
    @BeforeEach
    public void setUp() {
        manager = new TaskInboxManager();
        testTasks = createTestTasks();
    }
    
    // ========== RIGHT - Right Results ==========
    
    @Test
    public void testFilterByStatus() {
        List<Task> submitted = manager.filterByStatus(testTasks, TaskStatus.SUBMITTED);
        assertEquals(2, submitted.size());
        assertTrue(submitted.stream().allMatch(t -> t.getStatus() == TaskStatus.SUBMITTED));
    }
    
    @Test
    public void testSearchByTitle() {
        List<Task> results = manager.searchByTitle(testTasks, "Assignment");
        assertEquals(2, results.size());
    }
    
    @Test
    public void testSortBySubmissionDate() {
        List<Task> sorted = manager.sortBySubmissionDate(testTasks, true);
        assertTrue(sorted.get(0).getSubmissionDate()
                .isBefore(sorted.get(sorted.size() - 1).getSubmissionDate()));
    }
    
    // ========== BOUNDARY - Boundary Conditions ==========
    
    @Test
    public void testFilterEmptyList() {
        List<Task> empty = manager.filterByStatus(new ArrayList<>(), TaskStatus.SUBMITTED);
        assertEquals(0, empty.size());
    }
    
    @Test
    public void testSearchEmptyKeyword() {
        List<Task> results = manager.searchByTitle(testTasks, "");
        assertEquals(0, results.size());
    }
    
    @Test
    public void testNullInputs() {
        assertEquals(0, manager.filterByStatus(null, TaskStatus.SUBMITTED).size());
        assertEquals(0, manager.searchByTitle(null, "keyword").size());
        assertEquals(0, manager.sortBySubmissionDate(null, true).size());
    }
    
    @Test
    public void testGetTaskCountBoundaries() {
        assertEquals(0, manager.getTaskCount(null));
        assertEquals(0, manager.getTaskCount(new ArrayList<>()));
        assertEquals(1, manager.getTaskCount(Collections.singletonList(testTasks.get(0))));
        assertEquals(testTasks.size(), manager.getTaskCount(testTasks));
    }
    
    // ========== CROSS-CHECK ==========
    
    @Test
    public void testCrossCheckFiltering() {
        List<Task> filtered = manager.filterByStatus(testTasks, TaskStatus.SUBMITTED);
        
        long manualCount = testTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.SUBMITTED)
                .count();
        
        assertEquals(manualCount, filtered.size());
    }
    
    // ========== ERROR - Error Conditions ==========
    
    @Test
    public void testSearchCaseInsensitive() {
        List<Task> lower = manager.searchByTitle(testTasks, "assignment");
        List<Task> upper = manager.searchByTitle(testTasks, "ASSIGNMENT");
        assertEquals(lower.size(), upper.size());
    }
    
    // ========== PERFORMANCE ==========
    
    @Test
    public void testLargeListPerformance() {
        List<Task> largeBatch = new ArrayList<>();
        LocalDateTime base = LocalDateTime.now();
        
        for (int i = 0; i < 10000; i++) {
            Task task = new Task("T" + i, "s12345678", "Task " + i, 
                               base.plusMinutes(i), 5000);
            largeBatch.add(task);
        }
        
        long startTime = System.nanoTime();
        manager.sortBySubmissionDate(largeBatch, true);
        long endTime = System.nanoTime();
        
        long durationMs = (endTime - startTime) / 1_000_000;
        assertTrue(durationMs < 2000, "Sorting 10000 tasks should complete in under 2 seconds");
    }
    
    // Helper method
    private List<Task> createTestTasks() {
        LocalDateTime now = LocalDateTime.now();
        List<Task> tasks = new ArrayList<>();
        
        Task t1 = new Task("T1", "s12345678", "Assignment 1", now.minusDays(5), 5000);
        t1.setStatus(TaskStatus.SUBMITTED);
        
        Task t2 = new Task("T2", "s87654321", "Quiz 1", now.minusDays(3), 3000);
        t2.setStatus(TaskStatus.FEEDBACK_READY);
        
        Task t3 = new Task("T3", "s12345678", "Assignment 2", now.minusDays(1), 7000);
        t3.setStatus(TaskStatus.SUBMITTED);
        
        Task t4 = new Task("T4", "s11111111", "Project", now, 9000);
        t4.setStatus(TaskStatus.COMPLETE);
        
        tasks.add(t1);
        tasks.add(t2);
        tasks.add(t3);
        tasks.add(t4);
        
        return tasks;
    }
}

// ========== FEEDBACK STATUS MANAGER TESTS ==========
class FeedbackStatusManagerTest {
    
    private FeedbackStatusManager manager;
    
    @BeforeEach
    public void setUp() {
        manager = new FeedbackStatusManager();
    }
    
    // ========== RIGHT - Right Results ==========
    
    @Test
    public void testValidTransition() {
        Task task = createTask(TaskStatus.SUBMITTED);
        assertTrue(manager.transitionStatus(task, TaskStatus.FEEDBACK_READY));
        assertEquals(TaskStatus.FEEDBACK_READY, task.getStatus());
        assertNotNull(task.getFeedbackDate());
    }
    
    @Test
    public void testIsValidTransition() {
        assertTrue(manager.isValidTransition(TaskStatus.SUBMITTED, TaskStatus.FEEDBACK_READY));
        assertTrue(manager.isValidTransition(TaskStatus.SUBMITTED, TaskStatus.RESUBMIT));
        assertTrue(manager.isValidTransition(TaskStatus.FEEDBACK_READY, TaskStatus.COMPLETE));
        assertTrue(manager.isValidTransition(TaskStatus.RESUBMIT, TaskStatus.SUBMITTED));
    }
    
    @Test
    public void testGetFeedbackStatusSummary() {
        Task task = createTask(TaskStatus.SUBMITTED);
        assertEquals("Awaiting feedback", manager.getFeedbackStatusSummary(task));
        
        task.setStatus(TaskStatus.FEEDBACK_READY);
        assertEquals("Feedback available", manager.getFeedbackStatusSummary(task));
        
        task.setStatus(TaskStatus.COMPLETE);
        assertEquals("Task completed", manager.getFeedbackStatusSummary(task));
    }
    
    // ========== BOUNDARY - Boundary Conditions ==========
    
    @Test
    public void testTerminalState() {
        Task task = createTask(TaskStatus.COMPLETE);
        assertFalse(manager.transitionStatus(task, TaskStatus.SUBMITTED));
        assertFalse(manager.transitionStatus(task, TaskStatus.FEEDBACK_READY));
        assertEquals(TaskStatus.COMPLETE, task.getStatus());
    }
    
    @Test
    public void testInvalidTransitions() {
        assertFalse(manager.isValidTransition(TaskStatus.COMPLETE, TaskStatus.SUBMITTED));
        assertFalse(manager.isValidTransition(TaskStatus.SUBMITTED, TaskStatus.COMPLETE));
        assertFalse(manager.isValidTransition(TaskStatus.FEEDBACK_READY, TaskStatus.SUBMITTED));
    }
    
    @Test
    public void testNullInputs() {
        assertFalse(manager.transitionStatus(null, TaskStatus.SUBMITTED));
        assertFalse(manager.isValidTransition(null, TaskStatus.SUBMITTED));
        assertFalse(manager.isFeedbackOverdue(null));
    }
    
    // Time boundaries
    @Test
    public void testFeedbackOverdueBoundary() {
        LocalDateTime eightDaysAgo = LocalDateTime.now().minusDays(8);
        Task overdueTask = new Task("T1", "s12345678", "Old Task", eightDaysAgo, 5000);
        assertTrue(manager.isFeedbackOverdue(overdueTask));
        
        LocalDateTime sixDaysAgo = LocalDateTime.now().minusDays(6);
        Task notOverdueTask = new Task("T2", "s12345678", "Recent Task", sixDaysAgo, 5000);
        assertFalse(manager.isFeedbackOverdue(notOverdueTask));
    }
    
    @Test
    public void testDaysUntilDueBoundary() {
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        Task task = new Task("T1", "s12345678", "Task", yesterday, 5000);
        
        long daysRemaining = manager.getDaysUntilFeedbackDue(task);
        assertTrue(daysRemaining >= 5 && daysRemaining <= 7);
    }
    
    // ========== INVERSE - Inverse Relationships ==========
    
    @Test
    public void testTransitionInverse() {
        Task task = createTask(TaskStatus.SUBMITTED);
        
        assertTrue(manager.transitionStatus(task, TaskStatus.FEEDBACK_READY));
        assertEquals(TaskStatus.FEEDBACK_READY, task.getStatus());
        
        assertTrue(manager.transitionStatus(task, TaskStatus.RESUBMIT));
        assertEquals(TaskStatus.RESUBMIT, task.getStatus());
        
        assertTrue(manager.transitionStatus(task, TaskStatus.SUBMITTED));
        assertEquals(TaskStatus.SUBMITTED, task.getStatus());
    }
    
    // ========== CROSS-CHECK ==========
    
    @Test
    public void testCrossCheckOverdue() {
        LocalDateTime tenDaysAgo = LocalDateTime.now().minusDays(10);
        Task task = new Task("T1", "s12345678", "Task", tenDaysAgo, 5000);
        
        // Method 1: Manager
        boolean result1 = manager.isFeedbackOverdue(task);
        
        // Method 2: Manual check
        boolean result2 = LocalDateTime.now().isAfter(tenDaysAgo.plusDays(7));
        
        assertEquals(result1, result2);
    }
    
    // ========== ERROR - Error Conditions ==========
    
    @Test
    public void testInvalidStateTransitions() {
        Task task = createTask(TaskStatus.SUBMITTED);
        assertFalse(manager.transitionStatus(task, TaskStatus.COMPLETE));
        assertEquals(TaskStatus.SUBMITTED, task.getStatus());
    }
    
    @Test
    public void testFeedbackDateNotOverwritten() {
        Task task = createTask(TaskStatus.SUBMITTED);
        manager.transitionStatus(task, TaskStatus.FEEDBACK_READY);
        LocalDateTime firstDate = task.getFeedbackDate();
        
        manager.transitionStatus(task, TaskStatus.RESUBMIT);
        manager.transitionStatus(task, TaskStatus.SUBMITTED);
        manager.transitionStatus(task, TaskStatus.FEEDBACK_READY);
        
        assertEquals(firstDate, task.getFeedbackDate());
    }
    
    // ========== PERFORMANCE ==========
    
    @Test
    public void testStateTransitionPerformance() {
        long startTime = System.nanoTime();
        
        for (int i = 0; i < 100000; i++) {
            Task task = createTask(TaskStatus.SUBMITTED);
            manager.transitionStatus(task, TaskStatus.FEEDBACK_READY);
        }
        
        long endTime = System.nanoTime();
        long durationMicros = (endTime - startTime) / 1000;
        
        assertTrue(durationMicros / 100000 < 1, "Each state check should take less than 1 microsecond");
    }
    
    // Helper method
    private Task createTask(TaskStatus status) {
        Task task = new Task("T1", "s12345678", "Test Task", LocalDateTime.now(), 5000);
        task.setStatus(status);
        return task;
    }
}