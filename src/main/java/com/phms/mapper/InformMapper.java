package com.phms.mapper;

import com.phms.pojo.Inform;
import com.phms.pojo.User;
import com.phms.pojo.UserRole;
import com.phms.pojo.UserRoleExample;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface InformMapper {
    List<Inform> selectLatestInform(@Param("limit") int limit);
    Inform selectById(@Param("id") Long id);
    int insert(Inform inform);
    int deleteById(@Param("id") Long id);
    int update(Inform inform);
    int incrementViewCount(@Param("id") Long id);
    List<Inform> findAll();
    long count();
 // InformMapper.java
    List<Inform> findByPage(
            @Param("offset") int offset,
            @Param("limit") int limit,
            @Param("search") String search,
            @Param("orderBy") String orderBy);
    long countWithSearch(@Param("search") String search);
 // InformService.java
    List<Inform> getInformList(int page, int limit, String orderBy);
    List<Inform> findByPage(
        @Param("search") String search,
        @Param("orderBy") String orderBy);
	void insert(UserRole userRole);
	void updateByPrimaryKey(UserRole userRole);
	List<UserRole> selectByExample(UserRoleExample example);
	int updateByPrimaryKeySelective(User user);
	void deleteById(UserRoleExample example);
}
