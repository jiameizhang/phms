package com.phms.service;

import com.phms.model.ResultMap;
import com.phms.pojo.UserRole;
import com.phms.pojo.UserRoleExample;

import java.util.List;

public interface UserRoleService {
	List<UserRole> getRoleByUserId(String userId);

	boolean delUserRoleByRoleId(int id);

	ResultMap delUserRoleByUserIdAndRoleId(String userId, Integer roleId);

	String addUserRole(Integer roleId, String[] userIds);

	UserRole getUserRole(String userId);

	Integer getRoleIdByUserId(String string);

	int deleteByExample(UserRoleExample example);

	int insert(UserRole userRole);

	void updateUserRole(Long userId, Integer roleId);

	void updateUserRole(String userId, Integer roleId);
	
}
