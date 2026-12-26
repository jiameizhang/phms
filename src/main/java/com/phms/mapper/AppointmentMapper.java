package com.phms.mapper;

import com.phms.model.MMGridPageVoBean;
import com.phms.pojo.Appointment;
import com.phms.pojo.AppointmentExample;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface AppointmentMapper {

    long countByExample(AppointmentExample example);

    int deleteByExample(AppointmentExample example);

    int deleteByPrimaryKey(Long id);

    int insert(Appointment record);

    int insertSelective(Appointment record);

    List<Appointment> selectByExample(AppointmentExample example);

    Appointment selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") Appointment record, @Param("example") AppointmentExample example);

    int updateByExample(@Param("record") Appointment record, @Param("example") AppointmentExample example);

    int updateByPrimaryKeySelective(Appointment record);

    int updateByPrimaryKey(Appointment record);

    List<Map<String, Object>> getFreeTimeById(@Param("id") Long id, @Param("s") String s);
    List<Appointment> getByDoctorAndTime(@Param("doctorId") Long doctorId, @Param("appTime") Date appTime);
    List<Map<String, Object>> getBookedTimeSlots(@Param("doctorId") Long doctorId, @Param("date") String date);
    Appointment getDetailById(@Param("id") Long id);
    int countDetailListByLimit(Appointment appointment);
    List<Appointment> getAllByLimit(Appointment appointment);
    int countAllByLimit(Appointment appointment);
    List<Appointment> getDetailListByLimit(Appointment appointment);
    List<Appointment> selectByPage(Map<String, Object> params);
    
    int countByCondition(Map<String, Object> params);
 List<Appointment> getAppointmentsByPage(@Param("params") Map<String, Object> params);
    
    int countAppointments(@Param("params") Map<String, Object> params);

	List<Appointment> selectByDoctorId(Long doctorId);

	List<Appointment> getDoctorAppointments(Appointment appointment);
	int countDoctorAppointments(Appointment appointment);

    Appointment getByAppointmentNo(@Param("appointmentNo") String appointmentNo);
}