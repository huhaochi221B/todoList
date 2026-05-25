package com.todolist.service;

public interface AIService {

    void generatePlanTasks(Long planId, Long userId, String rawInput, String prompt);
}
