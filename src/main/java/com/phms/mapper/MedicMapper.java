package com.phms.mapper;

import com.phms.pojo.Appointment;
import com.phms.pojo.Medic;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;


import java.util.List;

import org.apache.ibatis.annotations.Select;


public interface MedicMapper {
	
    List<Medic> getAllByLimit();
    
    @Select("SELECT * FROM medic")
    @Results({
        @Result(column = "medic_id", property = "medicId", id = true),
        @Result(column = "medic_name", property = "medic_name"),
        @Result(column = "medic_price", property = "medic_price"),
        @Result(column = "medic_info", property = "medic_info"),
        @Result(column = "produce_time", property = "produce_time"),
        @Result(column = "out_time", property = "out_time")
    })
    List<Medic> getAvailableMedic();
}
