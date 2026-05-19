package com.cert.store;

import com.cert.entity.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStore {

    public final Map<String, Certificate> certificates = new ConcurrentHashMap<>();
    public final Map<String, Task> tasks = new ConcurrentHashMap<>();
    public final Map<String, Department> departments = new ConcurrentHashMap<>();
    public final Map<String, Employee> employees = new ConcurrentHashMap<>();
    public final Map<String, Business> businesses = new ConcurrentHashMap<>();
    public final Map<String, BusinessApplication> businessApplications = new ConcurrentHashMap<>();

    public DataStore() {
        initMockData();
    }

    private void initMockData() {
        Department dept1 = new Department();
        dept1.setId("DEPT001");
        dept1.setName("法务部");
        dept1.setManagerId("EMP002");
        departments.put(dept1.getId(), dept1);

        Department dept2 = new Department();
        dept2.setId("DEPT002");
        dept2.setName("财务部");
        dept2.setManagerId("EMP004");
        departments.put(dept2.getId(), dept2);

        Employee emp1 = new Employee();
        emp1.setId("EMP001");
        emp1.setName("张三");
        emp1.setDepartmentId("DEPT001");
        emp1.setPosition("法务专员");
        emp1.setIsActive(true);
        employees.put(emp1.getId(), emp1);
        dept1.getEmployeeIds().add(emp1.getId());

        Employee emp2 = new Employee();
        emp2.setId("EMP002");
        emp2.setName("李四");
        emp2.setDepartmentId("DEPT001");
        emp2.setPosition("法务经理");
        emp2.setIsActive(true);
        employees.put(emp2.getId(), emp2);
        dept1.getEmployeeIds().add(emp2.getId());

        Employee emp3 = new Employee();
        emp3.setId("EMP003");
        emp3.setName("王五");
        emp3.setDepartmentId("DEPT002");
        emp3.setPosition("财务专员");
        emp3.setIsActive(true);
        employees.put(emp3.getId(), emp3);
        dept2.getEmployeeIds().add(emp3.getId());

        Employee emp4 = new Employee();
        emp4.setId("EMP004");
        emp4.setName("赵六");
        emp4.setDepartmentId("DEPT002");
        emp4.setPosition("财务经理");
        emp4.setIsActive(true);
        employees.put(emp4.getId(), emp4);
        dept2.getEmployeeIds().add(emp4.getId());

        Certificate cert1 = new Certificate();
        cert1.setId("CERT001");
        cert1.setName("营业执照");
        cert1.setType("经营证照");
        cert1.setCertNumber("91310000MA12345678");
        cert1.setIssueDate(LocalDate.of(2020, 1, 15));
        cert1.setExpiryDate(LocalDate.of(2030, 1, 14));
        cert1.setResponsibleDeptId("DEPT001");
        cert1.setResponsiblePersonId("EMP001");
        cert1.setInspectionCycle(12);
        cert1.setLastInspectionDate(LocalDate.of(2025, 1, 10));
        cert1.setStatus("有效");
        cert1.setDescription("企业法人营业执照");
        cert1.setIsCritical(true);
        cert1.setCreateTime(LocalDate.now());
        cert1.setUpdateTime(LocalDate.now());

        CertificateHistory history1 = new CertificateHistory();
        history1.setId("HIST001");
        history1.setCertificateId("CERT001");
        history1.setVersion("v1");
        history1.setChangeReason("首次办理");
        history1.setChangedBy("system");
        history1.setChangeDate(LocalDate.of(2020, 1, 15));
        history1.setOldValue("-");
        history1.setNewValue("2025-01-14");
        cert1.getHistoryList().add(history1);

        CertificateHistory history2 = new CertificateHistory();
        history2.setId("HIST002");
        history2.setCertificateId("CERT001");
        history2.setVersion("v2");
        history2.setChangeReason("第一次续办，经营期限延长");
        history2.setChangedBy("张三");
        history2.setChangeDate(LocalDate.of(2024, 12, 1));
        history2.setOldValue("2025-01-14");
        history2.setNewValue("2030-01-14");
        cert1.getHistoryList().add(history2);

        certificates.put(cert1.getId(), cert1);

        Certificate cert2 = new Certificate();
        cert2.setId("CERT002");
        cert2.setName("税务登记证");
        cert2.setType("税务证照");
        cert2.setCertNumber("沪税登字310101MA12345678");
        cert2.setIssueDate(LocalDate.of(2020, 2, 20));
        cert2.setExpiryDate(LocalDate.now().plusDays(15));
        cert2.setResponsibleDeptId("DEPT002");
        cert2.setResponsiblePersonId("EMP003");
        cert2.setInspectionCycle(12);
        cert2.setLastInspectionDate(LocalDate.of(2025, 2, 15));
        cert2.setStatus("即将到期");
        cert2.setDescription("税务登记证");
        cert2.setIsCritical(true);
        cert2.setCreateTime(LocalDate.now());
        cert2.setUpdateTime(LocalDate.now());
        certificates.put(cert2.getId(), cert2);

        Certificate cert3 = new Certificate();
        cert3.setId("CERT003");
        cert3.setName("组织机构代码证");
        cert3.setType("组织机构");
        cert3.setCertNumber("MA123456-7");
        cert3.setIssueDate(LocalDate.of(2020, 3, 10));
        cert3.setExpiryDate(LocalDate.now().minusDays(10));
        cert3.setResponsibleDeptId("DEPT001");
        cert3.setResponsiblePersonId("EMP001");
        cert3.setInspectionCycle(12);
        cert3.setLastInspectionDate(LocalDate.of(2024, 3, 5));
        cert3.setStatus("已过期");
        cert3.setDescription("组织机构代码证");
        cert3.setIsCritical(false);
        cert3.setCreateTime(LocalDate.now());
        cert3.setUpdateTime(LocalDate.now());
        certificates.put(cert3.getId(), cert3);

        Business biz1 = new Business();
        biz1.setId("BIZ001");
        biz1.setName("新产品上线");
        biz1.setDescription("新产品发布上线业务");
        biz1.getRequiredCertIds().add("CERT001");
        biz1.getRequiredCertIds().add("CERT002");
        biz1.setStatus("正常");
        businesses.put(biz1.getId(), biz1);

        Business biz2 = new Business();
        biz2.setId("BIZ002");
        biz2.setName("对外投资");
        biz2.setDescription("对外投资业务");
        biz2.getRequiredCertIds().add("CERT001");
        biz2.getRequiredCertIds().add("CERT003");
        biz2.setStatus("受限");
        businesses.put(biz2.getId(), biz2);

        Task task1 = new Task();
        task1.setId("TASK001");
        task1.setCertificateId("CERT002");
        task1.setCertificateName("税务登记证");
        task1.setType("续办");
        task1.setStatus("材料准备");
        task1.setAssigneeId("EMP003");
        task1.setAssigneeName("王五");
        task1.setDepartmentId("DEPT002");
        task1.setDueDate(LocalDate.now().plusDays(10));
        task1.setCreateTime(LocalDateTime.now().minusDays(5));
        task1.setUpdateTime(LocalDateTime.now());
        task1.setIsOverdue(false);
        tasks.put(task1.getId(), task1);

        Task task2 = new Task();
        task2.setId("TASK002");
        task2.setCertificateId("CERT003");
        task2.setCertificateName("组织机构代码证");
        task2.setType("续办");
        task2.setStatus("提交审核");
        task2.setAssigneeId("EMP004");
        task2.setAssigneeName("赵六");
        task2.setDepartmentId("DEPT002");
        task2.setDueDate(LocalDate.now().minusDays(15));
        task2.setCreateTime(LocalDateTime.now().minusDays(45));
        task2.setUpdateTime(LocalDateTime.now().minusDays(20));
        task2.setIsOverdue(true);
        task2.setMaterialPreparationNote("已完成组织机构代码证年检材料准备，包括营业执照复印件、法人身份证明、公章等材料");
        tasks.put(task2.getId(), task2);
    }
}
