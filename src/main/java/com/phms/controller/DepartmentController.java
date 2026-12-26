package com.phms.controller;

import com.phms.pojo.Department;
import com.phms.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/department")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;

    /**
     * 获取所有科室列表
     */
    @RequestMapping("/listAll")
    @ResponseBody
    public Map<String, Object> listAll() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Department> departments = departmentService.getAllDepartments();
            result.put("data", departments);
            result.put("code", 0);
            result.put("msg", "获取成功");
        } catch (Exception e) {
            result.put("code", 1);
            result.put("msg", "获取科室列表失败");
        }
        return result;
    }

    /**
     * 根据ID获取科室详情
     */
    @RequestMapping("/getById")
    @ResponseBody
    public Map<String, Object> getById(Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Department department = departmentService.getById(id);
            if (department != null) {
                result.put("data", department);
                result.put("code", 0);
                result.put("msg", "获取成功");
            } else {
                result.put("code", 1);
                result.put("msg", "科室不存在");
            }
        } catch (Exception e) {
            result.put("code", 1);
            result.put("msg", "获取科室详情失败");
        }
        return result;
    }

    /**
     * 根据医生ID获取所属科室
     */
    @RequestMapping("/getByDoctorId")
    @ResponseBody
    public Map<String, Object> getByDoctorId(Long doctorId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Department department = departmentService.getByDoctorId(doctorId);
            if (department != null) {
                result.put("data", department);
                result.put("code", 0);
                result.put("msg", "获取成功");
            } else {
                result.put("code", 1);
                result.put("msg", "该医生未分配科室");
            }
        } catch (Exception e) {
            result.put("code", 1);
            result.put("msg", "获取科室失败");
        }
        return result;
    }
}