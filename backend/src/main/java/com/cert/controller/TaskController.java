package com.cert.controller;

import com.cert.common.Result;
import com.cert.entity.Task;
import com.cert.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping
    public Result<List<Task>> getAll() {
        return Result.success(taskService.getAllTasks());
    }

    @GetMapping("/{id}")
    public Result<Task> getById(@PathVariable String id) {
        Task task = taskService.getTaskById(id);
        return task != null ? Result.success(task) : Result.error("任务不存在");
    }

    @PutMapping("/{id}/status")
    public Result<Task> updateStatus(@PathVariable String id,
                                      @RequestBody Map<String, String> request) {
        String status = request.get("status");
        String note = request.get("note");
        Task updated = taskService.updateTaskStatus(id, status, note);
        return updated != null ? Result.success(updated) : Result.error("任务不存在");
    }

    @PutMapping("/{id}/reassign")
    public Result<Task> reassign(@PathVariable String id,
                                  @RequestBody Map<String, String> request) {
        String assigneeId = request.get("assigneeId");
        Task updated = taskService.reassignTask(id, assigneeId);
        return updated != null ? Result.success(updated) : Result.error("任务不存在");
    }

    @GetMapping("/assignee/{assigneeId}")
    public Result<List<Task>> getByAssignee(@PathVariable String assigneeId) {
        return Result.success(taskService.getTasksByAssignee(assigneeId));
    }

    @GetMapping("/overdue")
    public Result<List<Task>> getOverdue() {
        return Result.success(taskService.getOverdueTasks());
    }

    @PostMapping("/generate-renewal")
    public Result<Void> generateRenewalTasks() {
        taskService.generateRenewalTasks();
        return Result.success();
    }
}
