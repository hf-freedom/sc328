package com.cert.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Certificate {
    private String id;
    private String name;
    private String type;
    private String certNumber;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String responsibleDeptId;
    private String responsiblePersonId;
    private Integer inspectionCycle;
    private LocalDate lastInspectionDate;
    private String status;
    private String description;
    private Boolean isCritical;
    private LocalDate createTime;
    private LocalDate updateTime;
    private List<CertificateHistory> historyList = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getCertNumber() { return certNumber; }
    public void setCertNumber(String certNumber) { this.certNumber = certNumber; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public String getResponsibleDeptId() { return responsibleDeptId; }
    public void setResponsibleDeptId(String responsibleDeptId) { this.responsibleDeptId = responsibleDeptId; }
    public String getResponsiblePersonId() { return responsiblePersonId; }
    public void setResponsiblePersonId(String responsiblePersonId) { this.responsiblePersonId = responsiblePersonId; }
    public Integer getInspectionCycle() { return inspectionCycle; }
    public void setInspectionCycle(Integer inspectionCycle) { this.inspectionCycle = inspectionCycle; }
    public LocalDate getLastInspectionDate() { return lastInspectionDate; }
    public void setLastInspectionDate(LocalDate lastInspectionDate) { this.lastInspectionDate = lastInspectionDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Boolean getIsCritical() { return isCritical; }
    public void setIsCritical(Boolean isCritical) { this.isCritical = isCritical; }
    public LocalDate getCreateTime() { return createTime; }
    public void setCreateTime(LocalDate createTime) { this.createTime = createTime; }
    public LocalDate getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDate updateTime) { this.updateTime = updateTime; }
    public List<CertificateHistory> getHistoryList() { return historyList; }
    public void setHistoryList(List<CertificateHistory> historyList) { this.historyList = historyList; }
}
