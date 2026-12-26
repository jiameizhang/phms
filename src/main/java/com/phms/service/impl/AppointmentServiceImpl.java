package com.phms.service.impl;

import com.phms.mapper.AppointmentMapper;
import com.phms.model.MMGridPageVoBean;
import com.phms.pojo.Appointment;
import com.phms.service.AppointmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AppointmentServiceImpl implements AppointmentService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    AppointmentMapper appointmentMapper;

    @Override
    public MMGridPageVoBean<Appointment> getAllByLimit(Appointment appointment) {
        MMGridPageVoBean<Appointment> vo = new MMGridPageVoBean<>();
        try {
            int page = appointment.getPage() != null ? appointment.getPage() : 1;
            int limit = appointment.getLimit() != null ? appointment.getLimit() : 10;
            int begin = (page - 1) * limit;
            
            appointment.setPage(begin);
            appointment.setLimit(limit);

            List<Appointment> rows = appointmentMapper.getAllByLimit(appointment);
            int total = appointmentMapper.countAllByLimit(appointment);
            
            vo.setTotal(total);
            vo.setRows(rows);
        } catch (Exception e) {
            logger.error("查询异常", e);
            vo.setTotal(0);
            vo.setRows(new ArrayList<>());
        }
        return vo;
    }

    @Override
    public MMGridPageVoBean<Appointment> getDetailListByLimit(Appointment appointment) {
        MMGridPageVoBean<Appointment> vo = new MMGridPageVoBean<>();
        try {
            // 确保分页参数正确
            int page = appointment.getPage() != null ? appointment.getPage() : 0;
            int limit = appointment.getLimit() != null ? appointment.getLimit() : 10;
            
            appointment.setPage(page);
            appointment.setLimit(limit);

            List<Appointment> rows = appointmentMapper.getDetailListByLimit(appointment);
            int total = appointmentMapper.countDetailListByLimit(appointment);
            
            vo.setTotal(total);
            vo.setRows(rows);
        } catch (Exception e) {
            logger.error("查询详情异常", e);
            vo.setTotal(0);
            vo.setRows(new ArrayList<>());
        }
        return vo;
    }
    
    @Override
    public List<Appointment> getAppointmentsByPage(int offset, Integer limit, Integer status) {
        Map<String, Object> params = new HashMap<>();
        params.put("offset", offset);
        params.put("limit", limit);
        if (status != null) {
            params.put("status", status);
        }
        return appointmentMapper.selectByPage(params);
    }

    @Override
    public Appointment getByAppointmentNo(String appointmentNo) {
        return appointmentMapper.getByAppointmentNo(appointmentNo);
    }

    @Override
    public int countAppointments(Integer status) {
        Map<String, Object> params = new HashMap<>();
        if (status != null) {
            params.put("status", status);
        }
        return appointmentMapper.countByCondition(params);
    }
    
    @Override
    public void deleteById(Long id) {
        appointmentMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void add(Appointment categorization) {
        appointmentMapper.insert(categorization);
    }

    @Override
    public void update(Appointment appointment) {
        appointmentMapper.updateByPrimaryKeySelective(appointment);
    }

    @Override
    public Appointment getById(Long id) {
        return appointmentMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Map<String, Object>> getFreeTimeById(Long docId, String s) {
        return appointmentMapper.getFreeTimeById(docId, s);
    }
    @Override
    public List<Appointment> getByDoctorAndTime(Long doctorId, Date appTime) {
        return appointmentMapper.getByDoctorAndTime(doctorId, appTime);
    }

    @Override
    public List<Map<String, Object>> getBookedTimeSlots(Long doctorId, Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = sdf.format(date);
        return appointmentMapper.getBookedTimeSlots(doctorId, dateStr);
    }
    @Override
    public Appointment getDetailById(Long id) {
        return appointmentMapper.getDetailById(id);
    }

    @Override
    public boolean isTimeSlotBooked(Long doctorId, Date appTime) {
        List<Appointment> existing = appointmentMapper.getByDoctorAndTime(doctorId, appTime);
        return !existing.isEmpty();
    }
    @Override
    public List<Appointment> getAppointmentsByPage(Map<String, Object> params) {
        return appointmentMapper.getAppointmentsByPage(params);
    }

    @Override
    public int countAppointments(Map<String, Object> params) {
        return appointmentMapper.countAppointments(params);
    }
}
