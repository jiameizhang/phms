package com.phms.service.impl;

import com.phms.mapper.UserMapper;
import com.phms.mapper.UserRoleMapper;
import com.phms.model.MMGridPageVoBean;
import com.phms.model.ResultMap;
import com.phms.pojo.*;
import com.phms.service.UserService;
import com.phms.utils.Passwords;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private UserMapper userMapper;
	@Autowired
	private ResultMap resultMap;
	@Autowired
	private UserRoleMapper userRoleMapper;
	private final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

	/**
	 *      Description: 登录server <BR>
	 *      Remark: <BR>
	 * @param username 用户名
	 * @param password 密码
	 * @return <BR>
	 */
	@Override
	public ResultMap login(String username, String password) {
		// 从SecurityUtils里边创建一个 subject
		Subject subject = SecurityUtils.getSubject();
		// 在认证提交前准备 token（令牌）
		UsernamePasswordToken token = new UsernamePasswordToken(username, password);
		// 执行认证登陆
		try {
			subject.login(token);
		}catch (Exception e) {
			return ResultMap.error("用户名或密码错误");
		}
		User user = (User) subject.getPrincipal();
		// 根据权限，指定返回数据
		List<String> role = userRoleMapper.getRoles(user.getId()+"");
		if (!role.isEmpty()) {
			logger.info("欢迎登录------您的权限是{}", role);
			return resultMap.success().message("欢迎登陆");
		}
		return resultMap.fail().message("权限错误！");
	}

	/**
	 *      Description: 检测用户旧密码是否正确 <BR>
	 *      Remark: <BR>
	 * @param password
	 * @return <BR>
	 */
	@Override
	public boolean checkUserPassword(String password) {
		Subject subject = SecurityUtils.getSubject();
		User user = (User) subject.getPrincipal();
		// 防止session失效报错
		if (null != user) {
			String pass = user.getPassword();
			if (pass != null && Passwords.matches(password, pass)) {
				return true;
			}
		}
		return false;
	}

	/**
	 *      Description: 修改密码 <BR>
	 *      Remark: <BR>
	 * @param password
	 * @return <BR>
	 */
	@Override
	@Transactional // 事物注解
	public String updatePassword(String password) {
		Subject subject = SecurityUtils.getSubject();
		User user = (User) subject.getPrincipal();
		int n = 0;
		// 防止session失效报错
		if (null != user) {
			User upUser = new User();
			upUser.setPassword(Passwords.hash(password));
			UserExample userExample = new UserExample();
			try {
				userExample.createCriteria().andIdEqualTo(user.getId());
				n = userMapper.updateByExampleSelective(upUser, userExample);
			} catch (Exception e) {
				logger.error("修改密码异常", e);
				// 事物回滚
				TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
				return "ERROR";
			}
		}
		if (n != 0) {
			return "SUCCESS";
		}
		return "ERROR";
	}

	/**
	 *      Description: 根据用户id查询用户信息 <BR>
	 *      Remark: <BR>
	 * @param userId
	 * @return <BR>
	 */
	@Override
	public User selectUserByUserId(Long userId) {
		try {
			return userMapper.selectByPrimaryKey(userId);
		} catch (Exception e) {
			logger.error("根据用户id查询用户信息异常", e);
			return null;
		}
	}

	/**
	 *      Description: 根据权限id获取权限下所有用户 <BR>
	 *      Remark: <BR>
	 * @param roleId
	 * @return <BR>
	 */
	@Override
	public Object getAllUserByRoleId(Integer roleId, Integer page, Integer limit) {
	    int size = userMapper.countAllUserByRoleId(roleId);  // 获取角色对应的总用户数

	    Integer begin = (page - 1) * limit;  // 计算分页开始位置

	    List<User> rows = new ArrayList<>();
	    try {
	        rows = userMapper.getAllUsersByRoleIdWithPagination(roleId, begin, limit);  // 调用带分页的查询
	    } catch (Exception e) {
	        logger.error("根据权限id获取权限下所有用户异常", e);
	    }

	    MMGridPageVoBean<User> vo = new MMGridPageVoBean<>();
	    vo.setTotal(size);  // 设置总记录数
	    vo.setRows(rows);    // 设置分页数据

	    return vo;
	}

	/**
	 *      Description: 根据权限id获取不是这个权限所有用户 <BR>
	 *      Remark: <BR>
	 * @param roleId
	 * @return <BR>
	 */
	@Override
	public Object getAllUserByNotRoleId(Integer roleId, Integer page, Integer limit) {
		int size = userMapper.countAllUserByNotRoleId(roleId);

		Integer begin = (page - 1) * limit;
		Integer count = limit;

		List<User> rows = new ArrayList<>();
		try {
			rows = userMapper.getAllUserByNotRoleId(roleId, begin, count);
		} catch (Exception e) {
			logger.error("根据权限id获取不是这个权限所有用户异常", e);
		}

		MMGridPageVoBean<User> vo = new MMGridPageVoBean<>();
		vo.setTotal(size);
		vo.setRows(rows);

		return vo;
	}

	/**
	 *      Description: 根据用户id查看用户是否存在 <BR>
	 *      Remark: <BR>
	 * @param userId
	 * @return <BR>
	 */
	@Override
	public User selectByPrimaryKey(Long userId) {
		return userMapper.selectByPrimaryKey(userId);
	}

	@Override
	public List<User> getAdmins() {
		List<User> list = new ArrayList<User>();
		UserRoleExample example = new UserRoleExample();
		example.createCriteria().andRoleIdEqualTo(1);
		List<UserRole> userRoles = userRoleMapper.selectByExample(example);
		for (UserRole userRole : userRoles) {
			User user = userMapper.selectByPrimaryKey(Long.parseLong(userRole.getUserId()));
			list.add(user);
		}
		return list;
	}

	/**
	 *      Description: 根据条件查询用户 <BR>
	 *      Remark: <BR>
	 * @param userParameter
	 * @return <BR>
	 */
	@Override
	public Object getAllUserByLimit(UserParameter userParameter) {
		int size = 0;

		Integer begin = (userParameter.getPage() - 1) * userParameter.getLimit();
		userParameter.setPage(begin);

		List<User> rows = new ArrayList<>();
		try {
			rows = userMapper.getAllUserByLimit(userParameter);
			size = userMapper.countAllUserByLimit(userParameter);
		} catch (Exception e) {
			logger.error("根据条件查询用户 异常", e);
		}
		MMGridPageVoBean<User> vo = new MMGridPageVoBean<>();
		vo.setTotal(size);
		vo.setRows(rows);

		return vo;
	}

	/**
	 *      Description: 删除用户,并删除用户权限表 <BR>
	 *      Remark: <BR>
	 * @param id <BR>
	 */
	@Override
	@Transactional
	public void delUserById(Long id) {
		try {
			// 改变用户状态位为删除
			User user = new User();
			UserExample userExample = new UserExample();
			userExample.createCriteria().andIdEqualTo(id);

			// 删除用户角色表
			UserRoleExample userRoleExample = new UserRoleExample();
			userRoleExample.createCriteria().andUserIdEqualTo(id+"");
			userMapper.deleteByExample(userExample);// 更改用户状态
			userRoleMapper.deleteByExample(userRoleExample);// 删除用户权限表
		} catch (Exception e) {
			logger.error("删除用户出现异常", e);
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
		}
	}

	/**
	 *      Description: 增加单个用户,抛出异常 <BR>
	 *      Remark: <BR>
	 * @param user
	 * @throws Exception <BR>
	 */
	@Override
	public void addUser(User user) throws Exception {
		user.setImg("/imgs/avatar.svg");
		userMapper.insert(user);
	}

	/**
	 *      Description: 根据用户id更新用户 <BR>
	 *      Remark: <BR>
	 * @param user
	 * @return <BR>
	 */
	@Override
	public String updateUser(User user) {
	    try {
	        // 如果密码不为空，则加密
	        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
	            user.setPassword(Passwords.hash(user.getPassword()));
	        }
	        
	        int result = userMapper.updateByPrimaryKeySelective(user);
	        return result > 0 ? "SUCCESS" : "ERROR";
	    } catch (Exception e) {
	        logger.error("更新用户信息失败", e);
	        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
	        return "ERROR";
	    }
	}
	@Override
	public String updateUserAvatar(Long userId, String avatarPath) {
	    try {
	        User user = new User();
	        user.setId(userId);
	        user.setImg(avatarPath);
	        userMapper.updateByPrimaryKeySelective(user);
	        return "SUCCESS";
	    } catch (Exception e) {
	        logger.error("更新用户头像失败", e);
	        return "更新头像失败: " + e.getMessage();
	    }
	}
	@Override
	public List<User> getAllUser() {
		List<User> list = new ArrayList<User>();
		UserRoleExample example = new UserRoleExample();
		example.createCriteria().andRoleIdNotEqualTo(4);
		List<UserRole> userRoles = userRoleMapper.selectByExample(example);
		for (UserRole userRole : userRoles) {
			User user = userMapper.selectByPrimaryKey(Long.parseLong(userRole.getUserId()));
			list.add(user);
		}
		return list;
	}

	/**
	 * Description: 根据id获取管理员 <BR>
	 *
	 * @param userId
	 * @return
	 */
	@Override
	public User getAdminById(Long userId) {
		return userMapper.selectByPrimaryKey(userId);
	}

	@Override
	public Object getAllDelUserByLimit(UserParameter userParameter) {
		int size = 0;

		Integer begin = (userParameter.getPage() - 1) * userParameter.getLimit();
		userParameter.setPage(begin);

		List<User> rows = new ArrayList<>();
		try {
			rows = userMapper.getAllDelUserByLimit(userParameter);
			size = userMapper.countAllDelUserByLimit(userParameter);
		} catch (Exception e) {
			logger.error("根据条件查询用户 异常", e);
		}
		MMGridPageVoBean<User> vo = new MMGridPageVoBean<>();
		vo.setTotal(size);
		vo.setRows(rows);

		return vo;
	}


	/**
	 *      Description: 根据旧用户id更改用户信息 <BR>
	 *      Remark: <BR>
	 * @param oldId
	 * @param user
	 * @return <BR>
	 */
	@Override
	public String updateUser(Long oldId, User user) {
		UserExample example = new UserExample();
		example.createCriteria().andIdEqualTo(oldId);
		try {
			String pass = user.getPassword();
			boolean xgpass = false;
			User oldUser = userMapper.selectByPrimaryKey(oldId);
			if (pass != null && !pass.equals("")) {
				user.setPassword(Passwords.hash(pass));
				xgpass = true;
			} else {
				user.setPassword(oldUser.getPassword());
			}
			user.setCreateTime(oldUser.getCreateTime());

			// 更新用户权限表
			UserRoleExample userRoleExample = new UserRoleExample();
			userRoleExample.createCriteria().andUserIdEqualTo(oldId+"");
			List<UserRole> olds = userRoleMapper.selectByExample(userRoleExample);
			for (UserRole userRole : olds) {
				userRole.setUserId(user.getId()+"");
				userRoleMapper.updateByExampleSelective(userRole, userRoleExample);
			}
			userMapper.updateByExample(user, example);

			// 系统管理员自己修改自己
			Subject subject = SecurityUtils.getSubject();
			User ad = (User) subject.getPrincipal();
			// 修改自己账号要重新登录
			// 修改自己密码要重新登录
			//
			if (!oldId.equals(user.getId()) && oldId.equals(ad.getId())) {
				return "LGINOUT";
			} else if (oldId.equals(ad.getId()) && xgpass) {
				return "LGINOUT";
			}
			return "SUCCESS";
		} catch (Exception e) {
			logger.error("根据用户id更新用户异常", e);
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			return "ERR";
		}
	}

	@Override
	public List<User> selectAllUser() {
		
		return userMapper.selectAllUser();
	}

	@Override
	public User getUserByPhoneAndName(String phone, String name) {
		return userMapper.getUserByPhoneAndName(phone, name);
	}

	@Override
	public void save(User user) {
		userMapper.insert(user);
	}

	// In UserServiceImpl.java - remove the duplicate method
	@Override
	public User getByIdCard(String idCard) {
	    return userMapper.selectByIdCard(idCard);
	}

	@Override
	public List<User> getDoctors(int offset, int limit) {
	    return userMapper.selectDoctors(offset, limit);
	}

	@Override
	public List<User> listDoctor() {
	    List<User> doctors = new ArrayList<>();
	    try {
	        UserRoleExample example = new UserRoleExample();
	        example.createCriteria().andRoleIdEqualTo(3);  

	        List<UserRole> userRoles = userRoleMapper.selectByExample(example);
	        
	        // 根据角色记录获取相应的用户信息
	        for (UserRole userRole : userRoles) {
	            User user = userMapper.selectByPrimaryKey(Long.parseLong(userRole.getUserId()));
	            doctors.add(user);
	        }
	    } catch (Exception e) {
	        logger.error("Error fetching doctors", e);
	    }
	    return doctors;
	}

	@Override
	public int getTotalDoctorCount() {
	    // Call to userMapper or another data source to get the doctor count
	    return userMapper.getDoctorCount(); // Assume getDoctorCount() is implemented in your UserMapper
	}
    @Override
    public Object searchUsersWithRole(Long id, String name, String phone, Integer roleId, Integer page, Integer limit) {
        int offset = (page - 1) * limit;
        
        List<UserRoleDTO> rows = userMapper.searchUsersWithRole(id, name, phone, roleId, offset, limit);
        int total = userMapper.countSearchUsersWithRole(id, name, phone, roleId);
        
        MMGridPageVoBean<UserRoleDTO> vo = new MMGridPageVoBean<>();
        vo.setTotal(total);
        vo.setRows(rows);
        
        return vo;
    }

    @Override
    public Integer getRoleIdByUserId(String userId) {
        try {
            return userRoleMapper.getRoleIdByUserId(userId);
        } catch (Exception e) {
            logger.error("获取用户角色ID失败", e);
            return null;
        }
    }
    @Override
    public String resetPassword(Long userId, String newPassword) {
        try {
            User user = new User();
            user.setId(userId);
            user.setPassword(Passwords.hash(newPassword));
            int result = userMapper.updateByPrimaryKeySelective(user);
            return result > 0 ? "SUCCESS" : "ERROR";
        } catch (Exception e) {
            logger.error("重置密码失败", e);
            return "ERROR";
        }
    }

    @Override
    public void updateUserRole(Long userId, Integer roleId) {
        try {
            userRoleMapper.updateUserRole(userId, roleId);
        } catch (Exception e) {
            logger.error("更新用户角色失败", e);
        }
    }



    @Override
    public UserRoleDTO getUserWithRole(Long userId) {
        UserRoleDTO dto = new UserRoleDTO();
        User user = userMapper.selectByPrimaryKey(userId);
        
        if (user != null) {
            dto.setUser(user);
            
            // 获取角色ID
            UserRoleExample example = new UserRoleExample();
            example.createCriteria().andUserIdEqualTo(userId.toString());
            List<UserRole> roles = userRoleMapper.selectByExample(example);
            
            if (!roles.isEmpty()) {
                dto.setRoleId(roles.get(0).getRoleId());
            } else {
                dto.setRoleId(0); // 默认无角色
            }
        }
        
        return dto;
    }
    @Override
    public List<User> getAllDoctors() {
        List<User> doctors = new ArrayList<>();
        try {
            UserRoleExample example = new UserRoleExample();
            example.createCriteria().andRoleIdEqualTo(3); // 3 是医生角色ID
            
            List<UserRole> userRoles = userRoleMapper.selectByExample(example);
            for (UserRole userRole : userRoles) {
                User user = userMapper.selectByPrimaryKey(Long.parseLong(userRole.getUserId()));
                if (user != null) {
                    doctors.add(user);
                }
            }
        } catch (Exception e) {
            logger.error("获取所有医生信息失败", e);
        }
        return doctors;
    }
    @Override
    public List<User> getDoctorsByDepartment(String department, int offset, int pageSize) {
        return userMapper.selectDoctorsByDepartmentPage(department, offset, pageSize);
    }

    @Override
    public int getDoctorCountByDepartment(String department) {
        return userMapper.countDoctorsByDepartment(department);
    }
    @Override
    public List<User> getDoctorsByDepartment(Long deptId) {
        try {
            // 确保查询条件包含角色ID=3(医生)和科室ID
            return userMapper.getDoctorsByDepartment(deptId);
        } catch (Exception e) {
            logger.error("获取科室医生失败", e);
            return Collections.emptyList();
        }
    }
    @Override
    public List<User> getDoctorsByDepartmentId(Long departmentId) {
        return userMapper.getDoctorsByDepartmentId(departmentId);
    }
    @Override
    public List<User> getDoctorsByDepartment(String department) {
        return userMapper.selectDoctorsByDepartment(department);
    }
    @Override
    public User getById(Long id) {
        return userMapper.selectByPrimaryKey(id);
    }
}
