package com.ontrack.service;

import com.ontrack.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class GradeCalculatorTest {
    
    private GradeCalculator calculator;
    
    @BeforeEach
    public void setUp() {
        calculator = new GradeCalculator();
    }
    
    // ========== RIGHT - Right Results ==========
    
    @Test
    public void testCalculateWeightedGrade() {
        Map<String, Double> grades = new HashMap<>();
        grades.put("Assignment", 80.0);
        grades.put("Exam", 90.0);
        
        Map<String, Double> weights = new HashMap<>();
        weights.put("Assignment", 0.4);
        weights.put("Exam", 0.6);
        
        double result = calculator.calculateWeightedGrade(grades, weights);
        assertEquals(86.0, result, 0.01);
    }
    
    @Test
    public void testCalculateAverageGrade() {
        List<Task> tasks = Arrays.asList(
            createTask("T1", 80.0),
            createTask("T2", 90.0),
            createTask("T3", 70.0)
        );
        
        assertEquals(80.0, calculator.calculateAverageGrade(tasks), 0.01);
    }
    
    @Test
    public void testGetLetterGrade() {
        assertEquals("HD", calculator.getLetterGrade(85));
        assertEquals("D", calculator.getLetterGrade(75));
        assertEquals("C", calculator.getLetterGrade(65));
        assertEquals("P", calculator.getLetterGrade(55));
        assertEquals("N", calculator.getLetterGrade(45));
    }
    
    @Test
    public void testCalculatePassRate() {
        List<Task> tasks = Arrays.asList(
            createTask("T1", 60.0),  // Pass
            createTask("T2", 80.0),  // Pass
            createTask("T3", 40.0),  // Fail
            createTask("T4", 70.0)   // Pass
        );
        
        assertEquals(75.0, calculator.calculatePassRate(tasks), 0.01);
    }
    
    // ========== BOUNDARY - Boundary Conditions ==========
    
    // Range - Grade boundaries
    @Test
    public void testLetterGradeBoundaries() {
        assertEquals("HD", calculator.getLetterGrade(80));  // Lower bound HD
        assertEquals("D", calculator.getLetterGrade(79));   // Just below HD
        assertEquals("D", calculator.getLetterGrade(70));   // Lower bound D
        assertEquals("C", calculator.getLetterGrade(69));   // Just below D
        assertEquals("C", calculator.getLetterGrade(60));   // Lower bound C
        assertEquals("P", calculator.getLetterGrade(59));   // Just below C
        assertEquals("P", calculator.getLetterGrade(50));   // Lower bound P
        assertEquals("N", calculator.getLetterGrade(49));   // Just below P
        assertEquals("N", calculator.getLetterGrade(0));    // Minimum
        assertEquals("HD", calculator.getLetterGrade(100)); // Maximum
    }
    
    // Cardinality - Empty, one, many
    @Test
    public void testAverageGradeCardinality() {
        // Zero tasks
        assertEquals(0.0, calculator.calculateAverageGrade(new ArrayList<>()), 0.01);
        
        // One task
        List<Task> oneTask = Collections.singletonList(createTask("T1", 75.0));
        assertEquals(75.0, calculator.calculateAverageGrade(oneTask), 0.01);
        
        // Many tasks
        List<Task> manyTasks = Arrays.asList(
            createTask("T1", 80.0),
            createTask("T2", 70.0),
            createTask("T3", 90.0)
        );
        assertEquals(80.0, calculator.calculateAverageGrade(manyTasks), 0.01);
    }
    
    // Reference - Null checks
    @Test
    public void testNullInputs() {
        assertEquals(0.0, calculator.calculateWeightedGrade(null, null), 0.01);
        assertEquals(0.0, calculator.calculateAverageGrade(null), 0.01);
        assertEquals(0.0, calculator.calculatePassRate(null), 0.01);
    }
    
    @Test
    public void testEmptyMaps() {
        assertEquals(0.0, calculator.calculateWeightedGrade(new HashMap<>(), new HashMap<>()), 0.01);
    }
    
    // ========== INVERSE - Inverse Relationships ==========
    
    @Test
    public void testPassRateInverse() {
        List<Task> tasks = Arrays.asList(
            createTask("T1", 60.0),  // Pass
            createTask("T2", 40.0),  // Fail
            createTask("T3", 70.0)   // Pass
        );
        
        double passRate = calculator.calculatePassRate(tasks);
        double failRate = 100.0 - passRate;
        
        assertEquals(66.67, passRate, 0.01);
        assertEquals(33.33, failRate, 0.01);
    }
    
    @Test
    public void testWeightedGradeComponents() {
        Map<String, Double> grades = new HashMap<>();
        grades.put("A", 80.0);
        grades.put("B", 60.0);
        
        Map<String, Double> weights = new HashMap<>();
        weights.put("A", 0.5);
        weights.put("B", 0.5);
        
        double weighted = calculator.calculateWeightedGrade(grades, weights);
        double average = (80.0 + 60.0) / 2;
        
        assertEquals(average, weighted, 0.01);
    }
    
    // ========== CROSS-CHECK - Alternative Methods ==========
    
    @Test
    public void testCrossCheckAverage() {
        List<Task> tasks = Arrays.asList(
            createTask("T1", 70.0),
            createTask("T2", 80.0),
            createTask("T3", 90.0)
        );
        
        // Method 1: Calculator
        double result1 = calculator.calculateAverageGrade(tasks);
        
        // Method 2: Manual calculation
        double result2 = (70.0 + 80.0 + 90.0) / 3.0;
        
        assertEquals(result1, result2, 0.01);
    }
    
    @Test
    public void testCrossCheckPassRate() {
        List<Task> tasks = Arrays.asList(
            createTask("T1", 60.0),  // Pass
            createTask("T2", 40.0),  // Fail
            createTask("T3", 50.0),  // Pass
            createTask("T4", 30.0)   // Fail
        );
        
        // Method 1: Calculator
        double result1 = calculator.calculatePassRate(tasks);
        
        // Method 2: Manual
        double result2 = (2.0 / 4.0) * 100.0;
        
        assertEquals(result1, result2, 0.01);
    }
    
    // ========== ERROR - Error Conditions ==========
    
    @Test
    public void testInvalidGradeRange() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.getLetterGrade(-1);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.getLetterGrade(101);
        });
    }
    
    @Test
    public void testInvalidScoresInList() {
        List<Task> tasks = Arrays.asList(
            createTask("T1", 150.0),  // Invalid
            createTask("T2", -10.0),  // Invalid
            createTask("T3", 80.0)    // Valid
        );
        
        // Should only count valid scores
        assertEquals(80.0, calculator.calculateAverageGrade(tasks), 0.01);
    }
    
    @Test
    public void testMismatchedWeights() {
        Map<String, Double> grades = new HashMap<>();
        grades.put("Assignment", 80.0);
        grades.put("Exam", 90.0);
        
        Map<String, Double> weights = new HashMap<>();
        weights.put("Assignment", 0.4);
        // Missing Exam weight
        
        double result = calculator.calculateWeightedGrade(grades, weights);
        assertEquals(80.0, result, 0.01);  // Only Assignment counted
    }
    
    // ========== PERFORMANCE - Performance Checks ==========
    
    @Test
    public void testAverageCalculationPerformance() {
        List<Task> largeBatch = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            largeBatch.add(createTask("T" + i, 50.0 + (i % 50)));
        }
        
        long startTime = System.nanoTime();
        calculator.calculateAverageGrade(largeBatch);
        long endTime = System.nanoTime();
        
        long durationMs = (endTime - startTime) / 1_000_000;
        assertTrue(durationMs < 2000, "10000 grade calculations should complete in under 2 seconds");
    }
    
    // Helper method
    private Task createTask(String id, double score) {
        Task task = new Task(id, "s12345678", "Task", LocalDateTime.now(), 5000);
        task.setScore(score);
        return task;
    }
}