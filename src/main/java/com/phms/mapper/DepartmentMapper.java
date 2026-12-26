package com.phms.mapper;

import com.phms.pojo.Department;
import java.util.List;

public interface DepartmentMapper {
    List<Department> selectAll();
    Department selectByPrimaryKey(Long id);
    Department selectByDoctorId(Long doctorId);
}