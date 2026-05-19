package com.cert.entity;

import java.time.LocalDate;
import java.util.List;

public class ComplianceStatus {
    private String businessId;
    private String businessName;
    private Boolean isCompliant;
    private String overallStatus;
    private List<CertComplianceDetail> certDetails;

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public Boolean getIsCompliant() { return isCompliant; }
    public void setIsCompliant(Boolean isCompliant) { this.isCompliant = isCompliant; }
    public String getOverallStatus() { return overallStatus; }
    public void setOverallStatus(String overallStatus) { this.overallStatus = overallStatus; }
    public List<CertComplianceDetail> getCertDetails() { return certDetails; }
    public void setCertDetails(List<CertComplianceDetail> certDetails) { this.certDetails = certDetails; }
}
