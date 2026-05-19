package com.cert.entity;

import java.time.LocalDate;

public class CertificateHistory {
    private String id;
    private String certificateId;
    private String version;
    private String changeReason;
    private String changedBy;
    private LocalDate changeDate;
    private String oldValue;
    private String newValue;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCertificateId() { return certificateId; }
    public void setCertificateId(String certificateId) { this.certificateId = certificateId; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getChangeReason() { return changeReason; }
    public void setChangeReason(String changeReason) { this.changeReason = changeReason; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    public LocalDate getChangeDate() { return changeDate; }
    public void setChangeDate(LocalDate changeDate) { this.changeDate = changeDate; }
    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }
    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }
}
