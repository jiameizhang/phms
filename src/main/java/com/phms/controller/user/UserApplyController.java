package com.phms.controller.user;

import com.phms.model.MMGridPageVoBean;
import com.phms.pojo.*;
import com.phms.service.*;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import java.text.SimpleDateFormat;
import java.util.*;

@Controller("UserApplyController")
@RequestMapping("/user/apply")
public class UserApplyController {
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private UserService userService;
    @Autowired
    private PetService petService;
    @Autowired
    private RoleService roleService;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @RequestMapping("/applyList")
    public String applyList(Long petId, Model model) {
        if (petId != null) {
            model.addAttribute("petId", petId);
        }
        return "user/applyList";
    }

    @RequestMapping("/applyListDoctor")
    public String applyListDoctor(Long petId, Model model) {
        if (petId != null) {
            model.addAttribute("petId", petId);
        }
        return "user/applyListDoctor";
    }

    @RequestMapping("/getAppointmentDetail")
    @ResponseBody
    public Map<String, Object> getAppointmentDetail(Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Appointment appointment = appointmentService.getDetailById(id);
            Subject subject = SecurityUtils.getSubject();
            User viewer = (User) subject.getPrincipal();
            if (appointment != null && (subject.hasRole("超级管理员")
                    || viewer.getId().equals(appointment.getUserId())
                    || viewer.getId().equals(appointment.getDoctorId()))) {
                // Get pet details
                Pet pet = petService.getById(appointment.getPetId());
                String petName = pet != null ? pet.getName() : "未知宠物";
                
                // Get doctor details
                String doctorName = "未指定";
                String departmentName = "未指定";
                if (appointment.getDoctorId() != null) {
                    User doctor = userService.getById(appointment.getDoctorId());
                    if (doctor != null) {
                        doctorName = doctor.getName();
                        departmentName = doctor.getDepartment();
                    }
                }
                
                // Format the appointment time
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm");
                String formattedTime = appointment.getAppTime() != null ? 
                    sdf.format(appointment.getAppTime()) : "无";
                
                // Build response data
                Map<String, Object> data = new HashMap<>();
                data.put("appointment", appointment);
                data.put("petName", petName);
                data.put("doctorName", doctorName);
                data.put("departmentName", departmentName);
                data.put("formattedTime", formattedTime);
                
                result.put("success", true);
                result.put("data", data);
            } else {
                result.put("success", false);
                result.put("msg", "预约不存在");
            }
        } catch (Exception e) {
            logger.error("获取预约详情失败", e);
            result.put("success", false);
            result.put("msg", "系统错误");
        }
        return result;
    }

 
    @RequestMapping("/getCurrentUserPets")
    @ResponseBody
    public Map<String, Object> getCurrentUserPets() {
        Map<String, Object> result = new HashMap<>();
        try {
            Subject subject = SecurityUtils.getSubject();
            User user = (User) subject.getPrincipal();
            
            // Get user's pets - you'll need to implement this service method
            List<Pet> pets = petService.getPetsByUserId(user.getId());
            
            result.put("code", 0);
            result.put("data", new HashMap<String, Object>() {{
                put("user", user);
                put("pets", pets);
            }});
        } catch (Exception e) {
            logger.error("获取用户宠物失败", e);
            result.put("code", 1);
            result.put("msg", "获取用户宠物失败");
        }
        return result;
    }

    @RequestMapping("/getBookedTimeSlots")
    @ResponseBody
    public Map<String, Object> getBookedTimeSlots(Long doctorId, String date) {
        Map<String, Object> result = new HashMap<>();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date appDate = sdf.parse(date);
            
            List<Map<String, Object>> bookedSlots = appointmentService.getBookedTimeSlots(doctorId, appDate);
            
            result.put("code", 0);
            result.put("data", bookedSlots);
        } catch (Exception e) {
            logger.error("获取时间段失败", e);
            result.put("code", 1);
            result.put("msg", "获取时间段失败");
        }
        return result;
    }

    @RequestMapping(value = "/del")
    @ResponseBody
    @Transactional
    public String delUser(Long id) {
        try {
            appointmentService.deleteById(id);
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("删除异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }

    @RequestMapping(value = "/add")
    public String addUserPage(Long id, Model model) {
        model.addAttribute("petId", id);
        return "user/applyAdd";
    }

    private boolean isTimeSlotBooked(Long doctorId, Date appTime) {
        List<Appointment> existingAppointments = appointmentService.getByDoctorAndTime(doctorId, appTime);
        return !existingAppointments.isEmpty();
    }

    @PostMapping("/getAllByLimit")
    @ResponseBody
    public Map<String, Object> getAllByLimit(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer status) {
        
        Map<String, Object> result = new HashMap<>();
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", user.getId());
            params.put("offset", (page - 1) * limit);
            params.put("limit", limit);
            params.put("roleId", 2);

            if (status != null) {
                params.put("status", status);
            }
            
            List<Appointment> appointments = appointmentService.getAppointmentsByPage(params);
            int total = appointmentService.countAppointments(params);
            
            result.put("code", 0);
            result.put("data", appointments);
            result.put("count", total);
        } catch (Exception e) {
            logger.error("查询预约记录失败", e);
            result.put("code", 1);
            result.put("msg", "查询预约记录失败");
        }
        
        return result;
    }
    @PostMapping("/getAllByLimitDoctor")
    @ResponseBody
    public Object getAllByLimitDoctor(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer status) {
        MMGridPageVoBean<Appointment> vo = new MMGridPageVoBean<>();
        Map<String, Object> result = new HashMap<>();
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();

        try {
            Map<String, Object> params = new HashMap<>();
            if (!subject.hasRole("医生") && !subject.hasRole("超级管理员")) return vo;
            params.put("roleId", user.getRoleId());
            if(user.getRoleId()==3){
                params.put("doctorId", user.getId());
            }
            params.put("offset", (page - 1) * limit);
            params.put("limit", limit);
            if (status != null) {
                params.put("status", status);
            }

            List<Appointment> appointments = appointmentService.getAppointmentsByPage(params);
            int total = appointmentService.countAppointments(params);
            vo.setTotal(total);
            vo.setRows(appointments);
        } catch (Exception e) {
            logger.error("查询预约记录失败", e);
        }

        return vo;
    }
    @PostMapping("/doAdd")
    @ResponseBody
    @Transactional
    public Map<String, Object> doAdd(@RequestBody Appointment appointment) {
        Map<String, Object> result = new HashMap<>();
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();
        
        try {
            // Validate pet selection
            if (appointment.getPetId() == null) {
                result.put("status", "error");
                result.put("msg", "请选择宠物");
                return result;
            }
            
            Pet owned = petService.getById(appointment.getPetId());
            if (user == null || owned == null || !user.getId().equals(owned.getUserId())
                    || appointment.getDoctorId() == null || appointment.getAppTime() == null) {
                result.put("status", "error");
                result.put("msg", "请检查宠物、医生和日期");
                return result;
            }
            User doctor = userService.getById(appointment.getDoctorId());
            if (doctor == null || !Integer.valueOf(3).equals(doctor.getRoleId()) || !subject.hasRole("普通用户")) {
                result.put("status", "error");
                result.put("msg", "请检查预约身份和医生");
                return result;
            }
            appointment.setId(null);
            // Validate date is within next 7 days
            Date appDate = appointment.getAppTime();
            Date now = new Date();
            Date maxDate = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000);
            
            if (appDate.before(now)) {
                result.put("status", "error");
                result.put("msg", "不能预约过去的时间");
                return result;
            }
            
            if (appDate.after(maxDate)) {
                result.put("status", "error");
                result.put("msg", "只能预约未来7天内的时间");
                return result;
            }
            
            // Check if time slot is already booked
            if (appointmentService.isTimeSlotBooked(appointment.getDoctorId(), appDate)) {
                result.put("status", "error");
                result.put("msg", "该时间段已被预约，请选择其他时间");
                return result;
            }
            
            // Generate unique appointment number (AP + yyyyMMddHHmmss + random 4 digits)
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String dateStr = sdf.format(new Date());
            String randomDigits = String.format("%04d", new Random().nextInt(10000));
            String appointmentNo = "AP" + dateStr + randomDigits;
            
            // Set appointment details
            appointment.setAppointmentNo(appointmentNo);
            appointment.setUserId(user.getId());
            appointment.setCreateTime(new Date());
            appointment.setStatus(1); // 1: 已预约
            appointment.setAddress(user.getAddress());
            // Save to database
            appointmentService.add(appointment);
            
            // Return success with appointment number
            result.put("status", "success");
            result.put("msg", "预约成功");
            result.put("appointmentNo", appointmentNo);
            result.put("appointmentId", appointment.getId()); // Return the generated ID
            
        } catch (Exception e) {
            logger.error("添加预约异常", e);
            result.put("status", "error");
            result.put("msg", "系统错误");
        }
        return result;
    }
 // UserApplyController.java - Updated getDoctorsByDepartment method
    @GetMapping("/getDoctorsByDepartment")
    @ResponseBody
    public Map<String, Object> getDoctorsByDepartment(@RequestParam Long departmentId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            if (departmentId == null) {
                result.put("code", 1);
                result.put("msg", "请先选择科室");
                return result;
            }
            
            // Get department name first
            Department department = departmentService.getById(departmentId);
            if (department == null) {
                result.put("code", 1);
                result.put("msg", "科室不存在");
                return result;
            }
            
            // Get doctors by department name (assuming department name is stored in user table)
            List<User> doctors = userService.getDoctorsByDepartment(department.getName());
            
            if (doctors == null || doctors.isEmpty()) {
                result.put("code", 1);
                result.put("msg", "该科室暂无医生");
            } else {
                result.put("code", 0);
                result.put("data", doctors);
                result.put("msg", "获取成功");
            }
        } catch (Exception e) {
            logger.error("获取医生列表失败", e);
            result.put("code", 1);
            result.put("msg", "获取医生列表失败: " + e.getMessage());
        }
        
        return result;
    }

    @RequestMapping("/getAvailableTimeSlots")
    @ResponseBody
    public Object getAvailableTimeSlots(Long doctorId, String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date appDate = sdf.parse(date);
            
            List<Map<String, Object>> bookedSlots = appointmentService.getBookedTimeSlots(doctorId, appDate);
            
            List<Map<String, String>> result = new ArrayList<>();
            for (Map<String, Object> slot : bookedSlots) {
                Map<String, String> timeMap = new HashMap<>();
                timeMap.put("time", slot.get("time").toString());
                result.add(timeMap);
            }
            
            return new HashMap<String, Object>() {{
                put("data", result);
                put("code", 0);
            }};
        } catch (Exception e) {
            logger.error("获取可用时间失败", e);
            return new HashMap<String, Object>() {{
                put("code", 1);
                put("msg", "获取时间失败");
            }};
        }
    }

    @RequestMapping(value = "/deldata")
    @ResponseBody
    public String delData(Appointment appointment) {
        try {
            appointmentService.deleteById(appointment.getId());
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("添加异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }

    @RequestMapping(value = "/chStatus")
    @ResponseBody
    @Transactional
    public String chStatus(Appointment appointment) {
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();

        try {
            Appointment original = appointmentService.getById(appointment.getId());
            if (original == null || !user.getId().equals(original.getDoctorId()) || !subject.hasRole("医生")) return "ERROR";
            original.setStatus(appointment.getStatus());
            appointmentService.update(original);
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("添加异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }

    @RequestMapping("/cancelAppointment")
    @ResponseBody
    @Transactional
    public String cancelAppointment(Long id) {
        try {
            Subject subject = SecurityUtils.getSubject();
            User currentUser = (User) subject.getPrincipal();
            
            Appointment appointment = appointmentService.getById(id);
            if (appointment == null) {
                return "预约不存在";
            }
            
            if (!appointment.getUserId().equals(currentUser.getId())) {
                return "无权操作";
            }
            
            if (appointment.getStatus() != 1 && appointment.getStatus() != 2) {
                return "当前状态不能取消";
            }
            
            appointment.setStatus(3);
            appointmentService.update(appointment);
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("取消预约失败", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }

    @RequestMapping("/rateAppointment")
    @ResponseBody
    @Transactional
    public String rateAppointment(Long id, Integer rating, String comment) {
        try {
            Appointment appointment = appointmentService.getById(id);
            if (appointment == null) {
                return "预约不存在";
            }
            User current = (User) SecurityUtils.getSubject().getPrincipal();
            if (!current.getId().equals(appointment.getUserId()) || !Integer.valueOf(4).equals(appointment.getStatus())
                    || rating == null || rating < 1 || rating > 5) return "ERROR";
            appointment.setRating(rating);
            appointment.setComment(comment);
            appointmentService.update(appointment);
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("评价提交失败", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }
    @RequestMapping("/getAllDepartments")
    @ResponseBody
    public Map<String, Object> getAllDepartments() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Department> departments = departmentService.getAllDepartments();
            result.put("data", departments);
            result.put("code", 0);
            result.put("msg", "获取成功");
        } catch (Exception e) {
            logger.error("获取科室列表失败", e);
            result.put("code", 1);
            result.put("msg", "获取科室列表失败");
        }
        return result;
    }
}