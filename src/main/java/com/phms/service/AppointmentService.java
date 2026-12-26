package com.phms.service;

import com.phms.model.MMGridPageVoBean;
import com.phms.pojo.Appointment;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface AppointmentService {
    Object getAllByLimit(Appointment appointment);

    void deleteById(Long id);

    void add(Appointment appointment);

    void update(Appointment appointment);

    Appointment getById(Long id);

    List<Map<String, Object>> getFreeTimeById(Long docId, String s);

	MMGridPageVoBean<Appointment> getDetailListByLimit(Appointment appointment);

	int countAppointments(Integer status);

	List<Appointment> getByDoctorAndTime(Long doctorId, Date appTime);

	List<Map<String, Object>> getBookedTimeSlots(Long doctorId, Date date);

	Appointment getDetailById(Long id);

	boolean isTimeSlotBooked(Long doctorId, Date appTime);

	List<Appointment> getAppointmentsByPage(Map<String, Object> params);

	int countAppointments(Map<String, Object> params);

	List<Appointment> getAppointmentsByPage(int offset, Integer limit, Integer status);

	Appointment getByAppointmentNo(String appointmentNo);
}
