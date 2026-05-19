package com.cert.service;

import com.cert.entity.Department;
import com.cert.entity.Employee;
import com.cert.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private CertificateService certificateService;

    public List<Employee> getAllEmployees() {
        return new ArrayList<>(dataStore.employees.values());
    }

    public Employee getEmployeeById(String id) {
        return dataStore.employees.get(id);
    }

    public Employee addEmployee(Employee employee) {
        employee.setId("EMP" + System.currentTimeMillis());
        employee.setIsActive(true);
        dataStore.employees.put(employee.getId(), employee);

        Department dept = dataStore.departments.get(employee.getDepartmentId());
        if (dept != null) {
            dept.getEmployeeIds().add(employee.getId());
        }

        return employee;
    }

    public Employee updateEmployee(String id, Employee employee) {
        Employee existing = dataStore.employees.get(id);
        if (existing == null) {
            return null;
        }
        existing.setName(employee.getName());
        existing.setDepartmentId(employee.getDepartmentId());
        existing.setPosition(employee.getPosition());
        existing.setIsActive(employee.getIsActive());

        if (!employee.getIsActive()) {
            certificateService.reassignTasksForEmployee(id);
        }

        return existing;
    }

    public boolean deleteEmployee(String id) {
        Employee emp = dataStore.employees.remove(id);
        if (emp != null) {
            Department dept = dataStore.departments.get(emp.getDepartmentId());
            if (dept != null) {
                dept.getEmployeeIds().remove(id);
            }
            certificateService.reassignTasksForEmployee(id);
            return true;
        }
        return false;
    }

    public List<Department> getAllDepartments() {
        return new ArrayList<>(dataStore.departments.values());
    }

    public Department getDepartmentById(String id) {
        return dataStore.departments.get(id);
    }

    public Department addDepartment(Department department) {
        department.setId("DEPT" + System.currentTimeMillis());
        dataStore.departments.put(department.getId(), department);
        return department;
    }
}
