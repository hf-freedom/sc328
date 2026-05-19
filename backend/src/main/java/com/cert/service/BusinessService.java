package com.cert.service;

import com.cert.entity.*;
import com.cert.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class BusinessService {

    @Autowired
    private DataStore dataStore;

    public List<Business> getAllBusinesses() {
        return new ArrayList<>(dataStore.businesses.values());
    }

    public Business getBusinessById(String id) {
        return dataStore.businesses.get(id);
    }

    public Business addBusiness(Business business) {
        business.setId("BIZ" + System.currentTimeMillis());
        business.setStatus("正常");
        dataStore.businesses.put(business.getId(), business);
        updateBusinessStatus(business);
        return business;
    }

    public Business updateBusiness(String id, Business business) {
        Business existing = dataStore.businesses.get(id);
        if (existing == null) {
            return null;
        }
        existing.setName(business.getName());
        existing.setDescription(business.getDescription());
        existing.setRequiredCertIds(business.getRequiredCertIds());
        updateBusinessStatus(existing);
        return existing;
    }

    public boolean deleteBusiness(String id) {
        return dataStore.businesses.remove(id) != null;
    }

    public ComplianceStatus checkCompliance(String businessId) {
        Business business = dataStore.businesses.get(businessId);
        if (business == null) {
            return null;
        }

        ComplianceStatus compliance = new ComplianceStatus();
        compliance.setBusinessId(businessId);
        compliance.setBusinessName(business.getName());

        List<CertComplianceDetail> details = new ArrayList<>();
        boolean allValid = true;
        boolean hasExpiredCritical = false;

        for (String certId : business.getRequiredCertIds()) {
            Certificate cert = dataStore.certificates.get(certId);
            CertComplianceDetail detail = new CertComplianceDetail();
            detail.setCertId(certId);

            if (cert == null) {
                detail.setCertName("未知证照");
                detail.setStatus("缺失");
                detail.setIsValid(false);
                allValid = false;
            } else {
                detail.setCertName(cert.getName());
                detail.setExpiryDate(cert.getExpiryDate());
                detail.setStatus(cert.getStatus());

                LocalDate today = LocalDate.now();
                boolean isValid = cert.getExpiryDate() == null || !cert.getExpiryDate().isBefore(today);
                detail.setIsValid(isValid);

                if (!isValid) {
                    allValid = false;
                    if (cert.getIsCritical()) {
                        hasExpiredCritical = true;
                    }
                }
            }
            details.add(detail);
        }

        compliance.setCertDetails(details);
        compliance.setIsCompliant(allValid);

        if (allValid) {
            compliance.setOverallStatus("合规");
        } else if (hasExpiredCritical) {
            compliance.setOverallStatus("严重不合规");
        } else {
            compliance.setOverallStatus("不合规");
        }

        return compliance;
    }

    public BusinessApplication applyForBusiness(String businessId, String applicantId, String applicantName) {
        ComplianceStatus compliance = checkCompliance(businessId);
        if (compliance == null) {
            return null;
        }

        BusinessApplication application = new BusinessApplication();
        application.setId("APP" + System.currentTimeMillis());
        application.setBusinessId(businessId);
        application.setBusinessName(compliance.getBusinessName());
        application.setApplicantId(applicantId);
        application.setApplicantName(applicantName);
        application.setApplyDate(LocalDate.now());

        if (!compliance.getIsCompliant()) {
            application.setStatus("已拒绝");
            StringBuilder rejectReason = new StringBuilder("证照不合规：");
            for (CertComplianceDetail detail : compliance.getCertDetails()) {
                if (!detail.getIsValid()) {
                    rejectReason.append(detail.getCertName()).append("(").append(detail.getStatus()).append("); ");
                }
            }
            application.setRejectReason(rejectReason.toString());
        } else {
            application.setStatus("已通过");
        }

        dataStore.businessApplications.put(application.getId(), application);
        return application;
    }

    public List<BusinessApplication> getApplications() {
        return new ArrayList<>(dataStore.businessApplications.values());
    }

    private void updateBusinessStatus(Business business) {
        ComplianceStatus compliance = checkCompliance(business.getId());
        if (compliance != null) {
            if (compliance.getIsCompliant()) {
                business.setStatus("正常");
            } else if ("严重不合规".equals(compliance.getOverallStatus())) {
                business.setStatus("受限");
            } else {
                business.setStatus("警告");
            }
        }
    }

    public void updateAllBusinessStatus() {
        for (Business business : dataStore.businesses.values()) {
            updateBusinessStatus(business);
        }
    }
}
