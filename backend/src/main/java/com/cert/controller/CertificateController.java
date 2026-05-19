package com.cert.controller;

import com.cert.common.Result;
import com.cert.entity.Certificate;
import com.cert.entity.CertificateHistory;
import com.cert.service.CertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/certificates")
@CrossOrigin(origins = "*")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @GetMapping
    public Result<List<Certificate>> getAll() {
        return Result.success(certificateService.getAllCertificates());
    }

    @GetMapping("/{id}")
    public Result<Certificate> getById(@PathVariable String id) {
        Certificate cert = certificateService.getCertificateById(id);
        return cert != null ? Result.success(cert) : Result.error("证照不存在");
    }

    @PostMapping
    public Result<Certificate> add(@RequestBody Certificate cert) {
        return Result.success(certificateService.addCertificate(cert));
    }

    @PutMapping("/{id}")
    public Result<Certificate> update(@PathVariable String id,
                                       @RequestBody Map<String, Object> request) {
        Certificate cert = new Certificate();
        cert.setName((String) request.get("name"));
        cert.setType((String) request.get("type"));
        cert.setCertNumber((String) request.get("certNumber"));
        cert.setIssueDate(java.time.LocalDate.parse((String) request.get("issueDate")));
        cert.setExpiryDate(java.time.LocalDate.parse((String) request.get("expiryDate")));
        cert.setResponsibleDeptId((String) request.get("responsibleDeptId"));
        cert.setResponsiblePersonId((String) request.get("responsiblePersonId"));
        cert.setInspectionCycle((Integer) request.get("inspectionCycle"));
        if (request.get("lastInspectionDate") != null) {
            cert.setLastInspectionDate(java.time.LocalDate.parse((String) request.get("lastInspectionDate")));
        }
        cert.setDescription((String) request.get("description"));
        cert.setIsCritical((Boolean) request.get("isCritical"));

        String changeReason = (String) request.getOrDefault("changeReason", "更新证照信息");
        String changedBy = (String) request.getOrDefault("changedBy", "system");

        Certificate updated = certificateService.updateCertificate(id, cert, changeReason, changedBy);
        return updated != null ? Result.success(updated) : Result.error("证照不存在");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        return certificateService.deleteCertificate(id) ? Result.success() : Result.error("证照不存在");
    }

    @GetMapping("/expiring/{days}")
    public Result<List<Certificate>> getExpiring(@PathVariable int days) {
        return Result.success(certificateService.getExpiringCertificates(days));
    }

    @GetMapping("/expired")
    public Result<List<Certificate>> getExpired() {
        return Result.success(certificateService.getExpiredCertificates());
    }

    @GetMapping("/{id}/history")
    public Result<List<CertificateHistory>> getHistory(@PathVariable String id) {
        return Result.success(certificateService.getCertificateHistory(id));
    }
}
