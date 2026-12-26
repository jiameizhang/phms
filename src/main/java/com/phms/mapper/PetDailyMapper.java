package com.phms.mapper;

import com.phms.pojo.PetDaily;
import com.phms.pojo.PetDailyExample;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PetDailyMapper {

    long countByExample(PetDailyExample example);

    int deleteByExample(PetDailyExample example);

    int deleteByPrimaryKey(Long id);

    int insert(PetDaily record);

    int insertSelective(PetDaily record);

    List<PetDaily> selectByExample(PetDailyExample example);

    PetDaily selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") PetDaily record, @Param("example") PetDailyExample example);

    int updateByExample(@Param("record") PetDaily record, @Param("example") PetDailyExample example);

    int updateByPrimaryKeySelective(PetDaily record);

    int updateByPrimaryKey(PetDaily record);

    List<PetDaily> getAllByLimit(PetDaily po);

    int countAllByLimit(PetDaily po);
}