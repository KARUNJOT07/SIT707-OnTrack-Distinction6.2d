package com.ontrack.service;

import com.ontrack.model.Task;
import com.ontrack.model.Task.TaskStatus;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TaskInboxManager {
    
    public List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        if (tasks == null || status == null) {
            return new ArrayList<>();
        }
        
        return tasks.stream()
                .filter(task -> task != null && task.getStatus() == status)
                .collect(Collectors.toList());
    }
    
    public List<Task> searchByTitle(List<Task> tasks, String keyword) {
        if (tasks == null || keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String lowerKeyword = keyword.toLowerCase().trim();
        
        return tasks.stream()
                .filter(task -> task != null && 
                              task.getTitle() != null &&
                              task.getTitle().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }
    
    public List<Task> sortBySubmissionDate(List<Task> tasks, boolean ascending) {
        if (tasks == null) {
            return new ArrayList<>();
        }
        
        List<Task> validTasks = tasks.stream()
                .filter(task -> task != null && task.getSubmissionDate() != null)
                .collect(Collectors.toList());
        
        Comparator<Task> comparator = Comparator.comparing(Task::getSubmissionDate);
        
        if (!ascending) {
            comparator = comparator.reversed();
        }
        
        validTasks.sort(comparator);
        return validTasks;
    }
    
    public int getTaskCount(List<Task> tasks) {
        if (tasks == null) {
            return 0;
        }
        return (int) tasks.stream().filter(task -> task != null).count();
    }
    
    public List<Task> getTasksByStudent(List<Task> tasks, String studentId) {
        if (tasks == null || studentId == null || studentId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        return tasks.stream()
                .filter(task -> task != null && 
                              studentId.equals(task.getStudentId()))
                .collect(Collectors.toList());
    }
}