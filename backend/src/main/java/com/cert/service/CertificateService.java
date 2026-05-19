package com.cert.service;

import com.cert.entity.Certificate;
import com.cert.entity.CertificateHistory;
import com.cert.entity.Employee;
import com.cert.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class CertificateService {

    @Autowired
    private DataStore dataStore;

    public List<Certificate> getAllCertificates() {
        return new ArrayList<>(dataStore.certificates.values());
    }

    public Certificate getCertificateById(String id) {
        return dataStore.certificates.get(id);
    }

    public Certificate addCertificate(Certificate cert) {
        cert.setId("CERT" + System.currentTimeMillis());
        cert.setCreateTime(LocalDate.now());
        cert.setUpdateTime(LocalDate.now());
        updateCertStatus(cert);
        dataStore.certificates.put(cert.getId(), cert);
        return cert;
    }

    public Certificate updateCertificate(String id, Certificate cert, String changeReason, String changedBy) {
        Certificate oldCert = dataStore.certificates.get(id);
        if (oldCert == null) {
            return null;
        }

        if (!Objects.equals(oldCert.getExpiryDate(), cert.getExpiryDate())) {
            CertificateHistory history = new CertificateHistory();
            history.setId("HIST" + System.currentTimeMillis());
            history.setCertificateId(id);
            history.setVersion("v" + (oldCert.getHistoryList().size() + 1));
            history.setChangeReason(changeReason);
            history.setChangedBy(changedBy);
            history.setChangeDate(LocalDate.now());
            history.setOldValue(oldCert.getExpiryDate().toString());
            history.setNewValue(cert.getExpiryDate().toString());
            oldCert.getHistoryList().add(history);
        }

        oldCert.setName(cert.getName());
        oldCert.setType(cert.getType());
        oldCert.setCertNumber(cert.getCertNumber());
        oldCert.setIssueDate(cert.getIssueDate());
        oldCert.setExpiryDate(cert.getExpiryDate());
        oldCert.setResponsibleDeptId(cert.getResponsibleDeptId());
        oldCert.setResponsiblePersonId(cert.getResponsiblePersonId());
        oldCert.setInspectionCycle(cert.getInspectionCycle());
        oldCert.setLastInspectionDate(cert.getLastInspectionDate());
        oldCert.setDescription(cert.getDescription());
        oldCert.setIsCritical(cert.getIsCritical());
        oldCert.setUpdateTime(LocalDate.now());
        updateCertStatus(oldCert);

        return oldCert;
    }

    public boolean deleteCertificate(String id) {
        return dataStore.certificates.remove(id) != null;
    }

    public List<Certificate> getExpiringCertificates(int days) {
        List<Certificate> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(days);

        for (Certificate cert : dataStore.certificates.values()) {
            if (cert.getExpiryDate() != null &&
                !cert.getExpiryDate().isBefore(today) &&
                !cert.getExpiryDate().isAfter(threshold)) {
                result.add(cert);
            }
        }
        return result;
    }

    public List<Certificate> getExpiredCertificates() {
        List<Certificate> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Certificate cert : dataStore.certificates.values()) {
            if (cert.getExpiryDate() != null && cert.getExpiryDate().isBefore(today)) {
                result.add(cert);
            }
        }
        return result;
    }

    public List<CertificateHistory> getCertificateHistory(String certId) {
        Certificate cert = dataStore.certificates.get(certId);
        return cert != null ? cert.getHistoryList() : new ArrayList<>();
    }

    private void updateCertStatus(Certificate cert) {
        LocalDate today = LocalDate.now();
        if (cert.getExpiryDate() == null) {
            cert.setStatus("有效");
            return;
        }
        if (cert.getExpiryDate().isBefore(today)) {
            cert.setStatus("已过期");
        } else if (cert.getExpiryDate().isBefore(today.plusDays(30))) {
            cert.setStatus("即将到期");
        } else {
            cert.setStatus("有效");
        }
    }

    public void reassignTasksForEmployee(String employeeId) {
        Employee employee = dataStore.employees.get(employeeId);
        if (employee == null || employee.getIsActive()) {
            return;
        }

        String departmentId = employee.getDepartmentId();
        String managerId = null;
        if (dataStore.departments.containsKey(departmentId)) {
            managerId = dataStore.departments.get(departmentId).getManagerId();
        }

        if (managerId == null) {
            return;
        }

        Employee manager = dataStore.employees.get(managerId);
        String managerName = manager != null ? manager.getName() : "未知";

        for (com.cert.entity.Task task : dataStore.tasks.values()) {
            if (employeeId.equals(task.getAssigneeId()) && !"完成".equals(task.getStatus())) {
                task.setAssigneeId(managerId);
                task.setAssigneeName(managerName);
                task.setUpdateTime(java.time.LocalDateTime.now());
            }
        }
    }
}
