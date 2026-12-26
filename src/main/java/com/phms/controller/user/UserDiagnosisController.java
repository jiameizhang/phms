package com.phms.controller.user;

import com.phms.pojo.Appointment;
import com.phms.pojo.Diagnosis;
import com.phms.pojo.User;
import com.phms.service.AppointmentService;
import com.phms.service.DiagnosisService;
import com.phms.service.PetService;
import com.phms.service.UserService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;

@Controller("UserDiagnosisController")
@RequestMapping("/user/diagnosis")
public class UserDiagnosisController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private DiagnosisService diagnosisService;
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private PetService petService;
    @Autowired
    private UserService userService;

    /**
     * 医生宠物健康史页面
     */
    @RequestMapping("/diagnosisListDoctor")
    public String diagnosisListDoctor(Long petId, Model model) {
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();
        model.addAttribute("doctorId", user.getId());

        if (petId != null) {
            model.addAttribute("petId", petId);
        } else {
            model.addAttribute("petId", "petId");
        }
        if (user.getRoleId() == 3) {
            return "user/diagnosisListDoctor";
        } else {
            return "user/diagnosisListAdmin";
        }

    }

    /**
     * 普通用户宠物健康史页面
     */
    @RequestMapping("/diagnosisList")
    public String diagnosisList(Long petId, Model model) {
        if (petId != null) {
            model.addAttribute("petId", petId);
        } else {
            model.addAttribute("petId", "petId");
        }
        return "user/diagnosisList";
    }

    /**
     * 普通用户返回查询数据
     */
    @RequestMapping("/getAllByLimit")
    @ResponseBody
    public Object getAllByLimit(Diagnosis diagnosis) {
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();
        diagnosis.setUserId(user.getId());
        return diagnosisService.getAllByLimit(diagnosis);
    }

    /**
     * 医生返回查询数据
     */
    @RequestMapping("/getAllByLimitDoctor")
    @ResponseBody
    public Object getAllByLimitDoctor(Diagnosis diagnosis) {
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();
        diagnosis.setDoctorId(user.getId());
        return diagnosisService.getAllByLimitDoctor(diagnosis);
    }

    /**
     * 管理员返回查询数据
     */
    @RequestMapping("/getAllByLimitAdmin")
    @ResponseBody
    public Object getAllByLimitAdmin(Diagnosis diagnosis) {
        return diagnosisService.getAllByLimit(diagnosis);
    }

    /**
     * 删除记录
     */
    @RequestMapping(value = "/del")
    @ResponseBody
    @Transactional
    public String del(Long id) {
        try {
            diagnosisService.deleteById(id);
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("删除异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }

    /**
     * 增加就诊页面
     */
    @RequestMapping(value = "/add")
    public String add(Long id, Model model) {
        Appointment appointment = appointmentService.getById(id);
        model.addAttribute("userId", appointment.getUserId());
        model.addAttribute("petId", appointment.getPetId());
        model.addAttribute("name", petService.getById(appointment.getPetId()).getName());
        model.addAttribute("userName", userService.getById(appointment.getUserId()).getName());
        model.addAttribute("appointmentId", id);
        model.addAttribute("appointment", appointment);
        return "user/diagnosisAdd";
    }

    /**
     * 编辑就诊页面
     */
    @RequestMapping(value = "/edit")
    public String edit(String appointmentNo,Long id, Model model) {
        Diagnosis diagnosis=diagnosisService.getById(id);
        if (diagnosis != null) {
            model.addAttribute("userId", diagnosis.getUserId());
            model.addAttribute("petId", diagnosis.getPetId());
            model.addAttribute("name", petService.getById(diagnosis.getPetId()).getName());
            model.addAttribute("userName", userService.getById(diagnosis.getUserId()).getName());
            model.addAttribute("phone", userService.getById(diagnosis.getUserId()).getPhone());
            model.addAttribute("diagnosis", diagnosis);
            model.addAttribute("appointmentNo", appointmentNo);

        }
        return "user/diagnosisEdit";
    }

    @RequestMapping(value = "/doAdd")
    @ResponseBody
    @Transactional
    public String doAdd(Diagnosis diagnosis, Long appointmentId) {
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();
        try {
            diagnosis.setDoctorId(user.getId());
            diagnosis.setCreateTime(new Date());
            diagnosis.setStatus(4); // 标记为已完成

            // 添加就诊记录
            diagnosisService.add(diagnosis);

            // 更新预约状态为已完成
            Appointment appointment = new Appointment();
            appointment.setId(appointmentId);
            appointment.setStatus(4);
            appointmentService.update(appointment);

            return "SUCCESS";
        } catch (Exception e) {
            logger.error("添加异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }
    @RequestMapping(value = "/doEdit")
    @ResponseBody
    @Transactional
    public String doEdit(Diagnosis diagnosis, Long appointmentId) {
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();
        try {
            diagnosis.setDoctorId(user.getId());
            diagnosis.setCreateTime(new Date());
            diagnosis.setStatus(4); // 标记为已完成

            // 编辑就诊记录
            diagnosisService.update(diagnosis);

            // 更新预约状态为已完成
            Appointment appointment = new Appointment();
            appointment.setId(appointmentId);
            appointment.setStatus(4);
            appointmentService.update(appointment);

            return "SUCCESS";
        } catch (Exception e) {
            logger.error("添加异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }
    /**
     * 修改状态
     */
    @RequestMapping(value = "/chStatus")
    @ResponseBody
    @Transactional
    public String chStatus(Diagnosis diagnosis) {
        Subject subject = SecurityUtils.getSubject();
        User user = (User) subject.getPrincipal();
        try {
            diagnosis.setDoctorId(user.getId());
            diagnosisService.update(diagnosis);
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("状态修改异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }
}