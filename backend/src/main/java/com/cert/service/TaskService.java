package com.cert.service;

import com.cert.entity.Certificate;
import com.cert.entity.Employee;
import com.cert.entity.Task;
import com.cert.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private CertificateService certificateService;

    public List<Task> getAllTasks() {
        return new ArrayList<>(dataStore.tasks.values());
    }

    public Task getTaskById(String id) {
        return dataStore.tasks.get(id);
    }

    public Task createTask(Certificate cert) {
        Task task = new Task();
        task.setId("TASK" + System.currentTimeMillis());
        task.setCertificateId(cert.getId());
        task.setCertificateName(cert.getName());
        task.setType("续办");
        task.setStatus("材料准备");
        task.setAssigneeId(cert.getResponsiblePersonId());

        Employee emp = dataStore.employees.get(cert.getResponsiblePersonId());
        task.setAssigneeName(emp != null ? emp.getName() : "未分配");
        task.setDepartmentId(cert.getResponsibleDeptId());
        task.setDueDate(cert.getExpiryDate().minusDays(15));
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        task.setIsOverdue(false);

        dataStore.tasks.put(task.getId(), task);
        return task;
    }

    public Task updateTaskStatus(String taskId, String status, String note) {
        Task task = dataStore.tasks.get(taskId);
        if (task == null) {
            return null;
        }

        switch (status) {
            case "材料准备":
                task.setStatus(status);
                task.setMaterialPreparationNote(note);
                break;
            case "提交审核":
                task.setStatus(status);
                task.setSubmissionNote(note);
                break;
            case "结果确认":
                task.setStatus(status);
                task.setResultNote(note);
                break;
            case "完成":
                task.setStatus(status);
                task.setResultNote(note);
                Certificate cert = dataStore.certificates.get(task.getCertificateId());
                if (cert != null) {
                    cert.setExpiryDate(cert.getExpiryDate().plusYears(1));
                    cert.setStatus("有效");
                    cert.setUpdateTime(LocalDate.now());
                }
                break;
            default:
                task.setStatus(status);
        }

        task.setUpdateTime(LocalDateTime.now());
        return task;
    }

    public Task reassignTask(String taskId, String assigneeId) {
        Task task = dataStore.tasks.get(taskId);
        if (task == null) {
            return null;
        }
        Employee emp = dataStore.employees.get(assigneeId);
        task.setAssigneeId(assigneeId);
        task.setAssigneeName(emp != null ? emp.getName() : "未知");
        task.setUpdateTime(LocalDateTime.now());
        return task;
    }

    public List<Task> getTasksByAssignee(String assigneeId) {
        List<Task> result = new ArrayList<>();
        for (Task task : dataStore.tasks.values()) {
            if (assigneeId.equals(task.getAssigneeId())) {
                result.add(task);
            }
        }
        return result;
    }

    public List<Task> getOverdueTasks() {
        List<Task> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Task task : dataStore.tasks.values()) {
            if (!"完成".equals(task.getStatus()) && task.getDueDate() != null && task.getDueDate().isBefore(today)) {
                task.setIsOverdue(true);
                result.add(task);
            }
        }
        return result;
    }

    public void generateRenewalTasks() {
        List<Certificate> expiring = certificateService.getExpiringCertificates(30);
        for (Certificate cert : expiring) {
            boolean hasTask = false;
            for (Task task : dataStore.tasks.values()) {
                if (cert.getId().equals(task.getCertificateId()) && !"完成".equals(task.getStatus())) {
                    hasTask = true;
                    break;
                }
            }
            if (!hasTask) {
                createTask(cert);
            }
        }
    }
}
