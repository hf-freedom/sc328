package com.cert.entity;

import java.time.LocalDate;

public class CertComplianceDetail {
    private String certId;
    private String certName;
    private String status;
    private LocalDate expiryDate;
    private Boolean isValid;

    public String getCertId() { return certId; }
    public void setCertId(String certId) { this.certId = certId; }
    public String getCertName() { return certName; }
    public void setCertName(String certName) { this.certName = certName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public Boolean getIsValid() { return isValid; }
    public void setIsValid(Boolean isValid) { this.isValid = isValid; }
}
