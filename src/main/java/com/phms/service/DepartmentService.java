package com.phms.service;

import com.phms.pojo.Department;
import java.util.List;

public interface DepartmentService {
    List<Department> getAllDepartments();
    Department getById(Long id);
    Department getByDoctorId(Long doctorId);
    
}