package com.cert.service;

import com.cert.entity.Certificate;
import com.cert.entity.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduledTaskService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTaskService.class);

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private BusinessService businessService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void scanExpiringCertificates() {
        logger.info("开始扫描即将到期证照...");
        List<Certificate> expiring = certificateService.getExpiringCertificates(30);
        logger.info("发现 {} 个即将到期的证照", expiring.size());

        for (Certificate cert : expiring) {
            logger.info("证照 {} 将于 {} 到期，生成续办任务", cert.getName(), cert.getExpiryDate());
        }

        taskService.generateRenewalTasks();
        businessService.updateAllBusinessStatus();
        logger.info("即将到期证照扫描完成");
    }

    @Scheduled(cron = "0 0 9 * * ?")
    public void scanExpiredCertificates() {
        logger.info("开始扫描已过期证照...");
        List<Certificate> expired = certificateService.getExpiredCertificates();
        logger.info("发现 {} 个已过期的证照", expired.size());

        for (Certificate cert : expired) {
            logger.warn("证照 {} 已过期，过期日期: {}", cert.getName(), cert.getExpiryDate());
        }

        businessService.updateAllBusinessStatus();
        logger.info("已过期证照扫描完成");
    }

    @Scheduled(cron = "0 0 10 * * ?")
    public void scanOverdueTasks() {
        logger.info("开始扫描续办超时任务...");
        List<Task> overdue = taskService.getOverdueTasks();
        logger.info("发现 {} 个超时的续办任务", overdue.size());

        for (Task task : overdue) {
            logger.warn("任务 {} (证照: {}) 已超期，应完成日期: {}",
                    task.getId(), task.getCertificateName(), task.getDueDate());
        }
        logger.info("续办超时任务扫描完成");
    }

    @Scheduled(cron = "0 */30 * * * ?")
    public void updateTaskOverdueStatus() {
        LocalDate today = LocalDate.now();
        for (Task task : taskService.getAllTasks()) {
            if (!"完成".equals(task.getStatus()) && task.getDueDate() != null) {
                task.setIsOverdue(task.getDueDate().isBefore(today));
            }
        }
    }
}
