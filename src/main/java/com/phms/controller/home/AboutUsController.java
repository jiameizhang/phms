package com.phms.controller.home;

import com.phms.pojo.User;
import com.phms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/home")
public class AboutUsController {

    @Autowired
    private UserService userService;

    @GetMapping("/about")
    public Map<String, Object> getDoctors(
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int pageSize) {
        
        int offset = (page - 1) * pageSize;
        Map<String, Object> response = new HashMap<>();

        if (department != null && !department.isEmpty()) {
            // 获取特定科室的医生
            List<User> doctors = userService.getDoctorsByDepartment(department, offset, pageSize);
            int total = userService.getDoctorCountByDepartment(department);
            response.put("doctors", doctors.stream().map(user -> {
                Map<String, Object> card = new HashMap<>();
                card.put("name", user.getName());
                card.put("img", user.getImg());
                card.put("department", user.getDepartment());
                return card;
            }).collect(java.util.stream.Collectors.toList()));
            response.put("total", total);
        } else {
            // 获取所有医生
            List<User> doctors = userService.getDoctors(offset, pageSize);
            int total = userService.getTotalDoctorCount();
            response.put("doctors", doctors.stream().map(user -> {
                Map<String, Object> card = new HashMap<>();
                card.put("name", user.getName());
                card.put("img", user.getImg());
                card.put("department", user.getDepartment());
                return card;
            }).collect(java.util.stream.Collectors.toList()));
            response.put("total", total);
        }
        
        return response;
    }
}