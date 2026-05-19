package com.cert.controller;

import com.cert.common.Result;
import com.cert.entity.Department;
import com.cert.entity.Employee;
import com.cert.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public Result<List<Employee>> getAllEmployees() {
        return Result.success(employeeService.getAllEmployees());
    }

    @GetMapping("/{id}")
    public Result<Employee> getEmployeeById(@PathVariable String id) {
        Employee emp = employeeService.getEmployeeById(id);
        return emp != null ? Result.success(emp) : Result.error("员工不存在");
    }

    @PostMapping
    public Result<Employee> addEmployee(@RequestBody Employee employee) {
        return Result.success(employeeService.addEmployee(employee));
    }

    @PutMapping("/{id}")
    public Result<Employee> updateEmployee(@PathVariable String id, @RequestBody Employee employee) {
        Employee updated = employeeService.updateEmployee(id, employee);
        return updated != null ? Result.success(updated) : Result.error("员工不存在");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteEmployee(@PathVariable String id) {
        return employeeService.deleteEmployee(id) ? Result.success() : Result.error("员工不存在");
    }

    @GetMapping("/departments")
    public Result<List<Department>> getAllDepartments() {
        return Result.success(employeeService.getAllDepartments());
    }

    @GetMapping("/departments/{id}")
    public Result<Department> getDepartmentById(@PathVariable String id) {
        Department dept = employeeService.getDepartmentById(id);
        return dept != null ? Result.success(dept) : Result.error("部门不存在");
    }

    @PostMapping("/departments")
    public Result<Department> addDepartment(@RequestBody Department department) {
        return Result.success(employeeService.addDepartment(department));
    }
}
