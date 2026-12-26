package com.phms.mapper;

import com.phms.pojo.Appointment;
import com.phms.pojo.User;
import com.phms.pojo.UserExample;
import com.phms.pojo.UserParameter;
import com.phms.pojo.UserRoleDTO;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
@Repository
public interface UserMapper {

    long countByExample(UserExample example);

    int deleteByExample(UserExample example);

    int deleteByPrimaryKey(Long id);

    int insert(User record);

    int insertSelective(User record);

    List<User> selectByExample(UserExample example);

    User selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") User record, @Param("example") UserExample example);

    int updateByExample(@Param("record") User record, @Param("example") UserExample example);

    int updateByPrimaryKeySelective(User record);

    int updateByPrimaryKey(User record);


    int countAllUserByRoleId(Integer roleId);

    List<User> getAllUserByRoleId(@Param("roleId") Integer roleId,
                                  @Param("begin") Integer begin, @Param("count") Integer count);

    int countAllUserByNotRoleId(Integer roleId);

    List<User> getAllUserByNotRoleId(@Param("roleId") Integer roleId,
                                     @Param("begin") Integer begin, @Param("count") Integer count);

    List<User> getAllUserByLimit(UserParameter userParameter);

    int countAllUserByLimit(UserParameter userParameter);

    List<User> getAllDelUserByLimit(UserParameter userParameter);

    int countAllDelUserByLimit(UserParameter userParameter);

    List<User> selectAllUser();

    User getByName(@Param("username") String username);

    User getUserByPhoneAndName(@Param("phone") String phone, @Param("name")String name);

    List<User> getAllUsersByRoleIdWithPagination(@Param("roleId") Integer roleId,
            @Param("begin") Integer begin, 
            @Param("count") Integer count);
    User selectByIdCard(@Param("idCard") String idCard);
 // In UserMapper.java
    List<User> selectDoctors(@Param("offset") int offset, @Param("limit") int limit);
    public int getDoctorCount();
        // 获取医生角色的用户列表（分页）
        List<User> selectDoctorsByRole(@Param("roleId") Integer roleId, 
                                        @Param("offset") Integer offset, 
                                        @Param("limit") Integer limit);

        int countSearchUsers(@Param("id") Long id,
                            @Param("name") String name,
                            @Param("phone") String phone,
                            @Param("roleId") Integer roleId);
     // 在UserMapper.java中添加
        List<UserRoleDTO> searchUsersWithRole(@Param("id") Long id, 
                                            @Param("name") String name,
                                            @Param("phone") String phone,
                                            @Param("roleId") Integer roleId,
                                            @Param("offset") Integer offset,
                                            @Param("limit") Integer limit);

        int countSearchUsersWithRole(@Param("id") Long id,
                                   @Param("name") String name,
                                   @Param("phone") String phone,
                                   @Param("roleId") Integer roleId);
     // UserRoleMapper.java
        Integer getRoleIdByUserId(String userId);

        List<User> selectDoctorsByDepartmentPage(@Param("department") String department, 
                @Param("offset") int offset, 
                @Param("limit") int limit);
int countDoctorsByDepartment(@Param("department") String department);

List<Appointment> getAppointmentsByDoctorAndDate(
        @Param("doctorId") Long doctorId, 
        @Param("startDate") Date startDate, 
        @Param("endDate") Date endDate
    );
    
    int countOverlappingAppointments(
        @Param("doctorId") Long doctorId, 
        @Param("startTime") Date startTime, 
        @Param("endTime") Date endTime
    );
    
    List<Appointment> getExpiredAppointments(
        @Param("beforeTime") Date beforeTime, 
        @Param("statuses") List<Integer> statuses
    );
    
    List<User> getDoctorsByDepartment(@Param("deptId") Long deptId);

	
	List<User> getDoctorsByDepartmentId(@Param("departmentId") Long departmentId);
	List<User> selectDoctorsByDepartment(@Param("department") String department);
}