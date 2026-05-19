package com.cert.controller;

import com.cert.common.Result;
import com.cert.entity.Business;
import com.cert.entity.BusinessApplication;
import com.cert.entity.ComplianceStatus;
import com.cert.service.BusinessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/businesses")
@CrossOrigin(origins = "*")
public class BusinessController {

    @Autowired
    private BusinessService businessService;

    @GetMapping
    public Result<List<Business>> getAll() {
        return Result.success(businessService.getAllBusinesses());
    }

    @GetMapping("/{id}")
    public Result<Business> getById(@PathVariable String id) {
        Business business = businessService.getBusinessById(id);
        return business != null ? Result.success(business) : Result.error("业务不存在");
    }

    @PostMapping
    public Result<Business> add(@RequestBody Business business) {
        return Result.success(businessService.addBusiness(business));
    }

    @PutMapping("/{id}")
    public Result<Business> update(@PathVariable String id, @RequestBody Business business) {
        Business updated = businessService.updateBusiness(id, business);
        return updated != null ? Result.success(updated) : Result.error("业务不存在");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        return businessService.deleteBusiness(id) ? Result.success() : Result.error("业务不存在");
    }

    @GetMapping("/{id}/compliance")
    public Result<ComplianceStatus> checkCompliance(@PathVariable String id) {
        ComplianceStatus status = businessService.checkCompliance(id);
        return status != null ? Result.success(status) : Result.error("业务不存在");
    }

    @PostMapping("/{id}/apply")
    public Result<BusinessApplication> apply(@PathVariable String id,
                                              @RequestBody Map<String, String> request) {
        String applicantId = request.get("applicantId");
        String applicantName = request.get("applicantName");
        BusinessApplication application = businessService.applyForBusiness(id, applicantId, applicantName);
        return application != null ? Result.success(application) : Result.error("申请失败");
    }

    @GetMapping("/applications")
    public Result<List<BusinessApplication>> getApplications() {
        return Result.success(businessService.getApplications());
    }
}
