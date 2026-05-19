package com.cert.entity;

import java.util.ArrayList;
import java.util.List;

public class Business {
    private String id;
    private String name;
    private String description;
    private List<String> requiredCertIds = new ArrayList<>();
    private String status;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getRequiredCertIds() { return requiredCertIds; }
    public void setRequiredCertIds(List<String> requiredCertIds) { this.requiredCertIds = requiredCertIds; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
