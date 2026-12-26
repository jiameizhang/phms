package com.phms.service.impl;

import com.phms.mapper.DepartmentMapper;
import com.phms.pojo.Department;
import com.phms.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {
    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    public List<Department> getAllDepartments() {
        return departmentMapper.selectAll();
    }

    @Override
    public Department getById(Long id) {
        return departmentMapper.selectByPrimaryKey(id);
    }

    @Override
    public Department getByDoctorId(Long doctorId) {
        return departmentMapper.selectByDoctorId(doctorId);
    }
}