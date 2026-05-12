package com.ontrack.service;

import com.ontrack.model.Task;
import java.util.List;
import java.util.Map;

public class GradeCalculator {
    
    public double calculateWeightedGrade(Map<String, Double> grades, Map<String, Double> weights) {
        if (grades == null || weights == null || grades.isEmpty() || weights.isEmpty()) {
            return 0.0;
        }
        
        double totalWeightedScore = 0.0;
        double totalWeight = 0.0;
        
        for (Map.Entry<String, Double> entry : grades.entrySet()) {
            String component = entry.getKey();
            Double grade = entry.getValue();
            Double weight = weights.get(component);
            
            if (grade != null && weight != null && grade >= 0 && grade <= 100) {
                totalWeightedScore += grade * weight;
                totalWeight += weight;
            }
        }
        
        if (totalWeight == 0) {
            return 0.0;
        }
        
        return totalWeightedScore / totalWeight;
    }
    
    public double calculateAverageGrade(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return 0.0;
        }
        
        double sum = 0.0;
        int count = 0;
        
        for (Task task : tasks) {
            if (task != null && task.getScore() >= 0 && task.getScore() <= 100) {
                sum += task.getScore();
                count++;
            }
        }
        
        return count > 0 ? sum / count : 0.0;
    }
    
    public String getLetterGrade(double score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100");
        }
        
        if (score >= 80) return "HD";
        if (score >= 70) return "D";
        if (score >= 60) return "C";
        if (score >= 50) return "P";
        return "N";
    }
    
    public double calculatePassRate(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return 0.0;
        }
        
        int totalTasks = 0;
        int passedTasks = 0;
        
        for (Task task : tasks) {
            if (task != null && task.getScore() >= 0 && task.getScore() <= 100) {
                totalTasks++;
                if (task.getScore() >= 50) {
                    passedTasks++;
                }
            }
        }
        
        return totalTasks > 0 ? (passedTasks * 100.0) / totalTasks : 0.0;
    }
}