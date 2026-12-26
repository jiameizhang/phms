package com.phms.controller.admin;

import com.phms.mapper.InformMapper;
import com.phms.mapper.UserMapper;
import com.phms.mapper.UserRoleMapper;
import com.phms.model.ResultMap;
import com.phms.pojo.Inform;
import com.phms.pojo.Page;
import com.phms.pojo.Role;
import com.phms.pojo.User;
import com.phms.pojo.UserParameter;
import com.phms.pojo.UserRole;
import com.phms.pojo.UserRoleDTO;
import com.phms.pojo.UserRoleExample;
import com.phms.service.*;
import com.phms.utils.Passwords;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员权限控制类
 */
@Controller("Admin")
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private PageService pageService;
	@Autowired
	private RoleService roleService;
	@Autowired
	private PageRoleService pageRoleService;
	@Autowired
	private UserRoleService userRoleService;
	@Autowired
	private UserService userService;
	@Autowired
	private InformService informService;
	@Autowired
	private UserRoleMapper userRoleMapper;
	@Autowired
	private UserMapper userMapper;
	

	private final Logger logger = LoggerFactory.getLogger(AdminController.class);

	/**
	 * Method name: page <BR>
	 * Description: 跳转到页面设置页面 <BR>
	 * 
	 * @param model
	 * @return String<BR>
	 */
	@RequestMapping("/page")
	public String page(Model model) {
		List<Page> pageList = pageService.getAllPage();
		model.addAttribute("pageList", pageList);
		return "sa/page";
	}

	/**
	 * Method name: role <BR>
	 * Description: 跳转到角色设置页面 <BR>
	 * 
	 * @param model
	 * @return String<BR>
	 */
	@RequestMapping("/role")
	public String role(Model model) {
		return "sa/role";
	}

	/**
	 * Method name: getAllRole <BR>
	 * Description: 获取所有权限 <BR>
	 * 
	 * @return List<Role><BR>
	 */
	@RequestMapping("/getAllRole")
	@ResponseBody
	public List<Role> getAllRole() {
		return roleService.getAllRole();
	}

	/**
	 * Method name: getAllPage <BR>
	 * Description: 获取所有页面 <BR>
	 * 
	 * @return List<Page><BR>
	 */
	@RequestMapping("/getAllPage")
	@ResponseBody
	public List<Page> getAllPage() {
		return pageService.getAllPage();
	}

	/**
	 * Method name: getPageByRole <BR>
	 * Description: 获取某个角色的权限页面 <BR>
	 */
	@RequestMapping("/getPageByRole")
	@ResponseBody
	public Object getPageByRole(Integer roleId) {
		return pageService.getAllPageByRoleId(roleId);
	}

	/**
	 * Method name: updatePageById <BR>
	 * Description: 根据页面id更新页面 <BR>
	 * 
	 * @param page
	 * @return ResultMap<BR>
	 */
	@RequestMapping("/updatePageById")
	@ResponseBody
	public ResultMap updatePageById(Page page) {
		return pageService.updatePageById(page);
	}

	/**
	 * Method name: addPage <BR>
	 * Description: 添加页面 <BR>
	 * 
	 * @param page
	 * @return Page<BR>
	 */
	@RequestMapping("/addPage")
	@ResponseBody
	public Page addPage(Page page) {
		return pageService.addPage(page);
	}

	/**
	 * Method name: delPageById <BR>
	 * Description: 根据页面id删除页面 <BR>
	 * 
	 * @param id
	 * @return ResultMap<BR>
	 */
	@RequestMapping("/delPageById")
	@ResponseBody
	public ResultMap delPageById(Integer id) {
		if (null == id) {
			return new ResultMap().fail().message("参数错误");
		}
		return pageService.delPageById(id);
	}

	/**
	 * Method name: addRole <BR>
	 * Description: 增加角色 <BR>
	 * 
	 * @param name
	 * @return String<BR>
	 */
	@RequestMapping("/addRole")
	@ResponseBody
	public String addRole(String name) {
		return roleService.addRole(name);
	}

	/**
	 * Method name: delManageRole <BR>
	 * Description: 根据角色id删除角色 <BR>
	 * 
	 * @param id
	 * @return String<BR>
	 */
	@RequestMapping("/delRole")
	@ResponseBody
	public String delRole(int id) {
		// 删除角色
		boolean flag1 = roleService.delRoleById(id);
		// 删除角色_权限表
		boolean flag2 = pageRoleService.delPageRoleByRoleId(id);
		// 删除某个角色的所有用户
		boolean flag3 = userRoleService.delUserRoleByRoleId(id);

		if (flag1 && flag2 && flag3) {
			return "SUCCESS";
		}
		return "ERROR";
	}

	/**
	 * Method name: addPageRoleByRoleId <BR>
	 * Description: 增加某个角色的权限页面 <BR>
	 * 
	 * @param roleId
	 * @param pageIds
	 * @return String<BR>
	 */
	@RequestMapping("/addPageRoleByRoleId")
	@ResponseBody
	public String addPageRoleByRoleId(Integer roleId, Integer[] pageIds) {

		if (null == roleId) {
			return "ERROR";
		}

		boolean flag1 = pageRoleService.delPageRoleByRoleId(roleId);
		boolean flag2 = pageRoleService.addPageRoles(roleId, pageIds);

		if (flag1 && flag2) {
			return "SUCCESS";
		}
		return "ERROR";
	}

	/**
	 * Method name: getAllUserByMap <BR>
	 * Description: 根据角色查询下面所有的人员/非角色下所有人员 <BR>
	 */
	@RequestMapping("/getAllUserByRoleId")
	@ResponseBody
	public Object getAllUserByRoleId(Integer roleId, String roleNot, Integer page, Integer limit) {
		if (null == roleNot) {
			return userService.getAllUserByRoleId(roleId, page, limit);
		}
		return userService.getAllUserByNotRoleId(roleId, page, limit);
	}

	/**
	 * Method name: delUserRoleByUserIdAndRoleId <BR>
	 * Description: 根据用户id权限id删除用户权限表 <BR>
	 * 
	 * @param userId
	 * @param roleId
	 * @return ResultMap<BR>
	 */
	@RequestMapping("/delUserRoleByUserIdAndRoleId")
	@ResponseBody
	public ResultMap delUserRoleByUserIdAndRoleId(String userId, Integer roleId) {
		return userRoleService.delUserRoleByUserIdAndRoleId(userId, roleId);
	}

	/**
	 * Method name: selectUserRole <BR>
	 * Description: 跳转到选择用户角色页面 <BR>
	 * 
	 * @return String<BR>
	 */
	@RequestMapping("/selectUserRole")
	public String selectUserRole() {
		return "sa/selectUserRole";
	}

	/**
	 * Method name: addUserRole <BR>
	 * Description: 增加用户的角色 <BR>
	 * 
	 * @param roleId
	 * @param userIds
	 * @return String<BR>
	 */
	@RequestMapping("/addUserRole")
	@ResponseBody
	public String addUserRole(Integer roleId, String[] userIds) {
		return userRoleService.addUserRole(roleId, userIds);
	}

	/**
	 * Method name: userAddPage <BR>
	 * Description: 用户添加页面 <BR>
	 * 
	 * @return String<BR>
	 */
	@RequestMapping(value = "/userAddPage")
	public String userAddPage() {
		return "sa/userAdd";
	}

	/**
	 * Method name: userPage <BR>
	 * Description: 用户管理页面 <BR>
	 * 
	 * @return String<BR>
	 */
	@RequestMapping(value = "/userPage")
	public String userPage() {
		return "sa/userList";
	}

	/**
	 * Method name: getAllUserByLimit <BR>
	 * Description: 根据条件获取所有用户 <BR>
	 * 
	 * @param userParameter
	 * @return Object<BR>
	 */
	@RequestMapping("/getAllUserByLimit")
	@ResponseBody
	public Object getAllUserByLimit(UserParameter userParameter) {
		return userService.getAllUserByLimit(userParameter);
	}

	/**
	 * Method name: getAllDelUserByLimit <BR>
	 * Description: 获取所有删除用户 <BR>
	 * 
	 * @param userParameter
	 * @return Object<BR>
	 */
	@RequestMapping("/getAllDelUserByLimit")
	@ResponseBody
	public Object getAllDelUserByLimit(UserParameter userParameter) {
		return userService.getAllDelUserByLimit(userParameter);
	}

	/**
	 * Method name: delUser <BR>
	 * Description: 批量删除用户 <BR>
	 * 
	 * @param ids
	 * @return String<BR>
	 */
	@RequestMapping(value = "delUser")
	@ResponseBody
	@Transactional
	public String delUser(Long[] ids) {
		Subject subject = SecurityUtils.getSubject();
		User user = (User) subject.getPrincipal();
		try {
			for (Long id : ids) {
				if (id.equals(user.getId())) {
					return "DontOP";
				}
				userService.delUserById(id);
			}
			return "SUCCESS";
		} catch (Exception e) {
			logger.error("根据用户id更新用户异常", e);
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			return "ERROR";
		}
	}

	/**
	 * Method name: addUserPage <BR>
	 * Description: 增加用户界面 <BR>
	 * 
	 * @return String<BR>
	 */
	@RequestMapping(value = "/addUserPage")
	public String addUserPage(Long userId, Model model) {
		model.addAttribute("manageUser", userId);
		if (null != userId) {
			User user = userService.selectByPrimaryKey(userId);
			model.addAttribute("manageUser", user);
		}
		return "sa/userAdd";
	}

	/**
	 * Method name: checkUserId <BR>
	 * Description: 检测用户账号是否存在 <BR>
	 * 
	 * @param userId
	 * @return User<BR>
	 */
	@ResponseBody
	@RequestMapping("/checkUserId")
	public User checkUserId(Long userId) {
		return userService.selectByPrimaryKey(userId);
	}

	/**
	 * Method name: addUser <BR>
	 * Description: 用户添加 <BR>
	 * 
	 * @param user
	 * @return String<BR>
	 */
	@ResponseBody
	@RequestMapping("/addUser")
	public String addUser(User user) {
		try {
			user.setPassword(Passwords.hash(user.getPassword()));
			int roleId = 0;
			user.setCreateTime(new Date());
			if("2".equals(user.getDepartment())){
				user.setDepartment("普通用户");
				roleId = 2;
			}
			if("3".equals(user.getDepartment())){
				user.setDepartment("医护人员");
				roleId = 3;
			}
			if("1".equals(user.getDepartment())){
				user.setDepartment("管理员");
				roleId = 1;
			}
			userService.addUser(user);

			User u = userService.getUserByPhoneAndName(user.getPhone(), user.getName());

			String[] ids = new String[1];
			ids[0] = u.getId()+"";
			// 医生角色
			userRoleService.addUserRole(roleId, ids);
			return "SUCCESS";
		} catch (Exception e) {
			return "ERR";
		}
	}
    @RequestMapping("/selectByPrimaryKey")
    @ResponseBody
    public UserRoleDTO selectByPrimaryKey(Long userId) {
        UserRoleDTO dto = new UserRoleDTO();
        User user = userService.selectByPrimaryKey(userId);
        
        if(user != null) {
            dto.setUser(user);
            Integer roleId = userService.getRoleIdByUserId(userId.toString());
            dto.setRoleId(roleId != null ? roleId : 0);
        }
        
        return dto;
    }
	/**
	 * Method name: delUserPage <BR>
	 * Description: 已删除用户列表 <BR>
	 * 
	 * @return String<BR>
	 */
	@RequestMapping("/delUserPage")
	@Transactional(rollbackFor = Exception.class)
	public String delUserPage() {
		return "sa/userDelPage";
	}
	@RequestMapping(value = "/addInformPage")
	@Transactional(rollbackFor = Exception.class)
	public String addInformPage() {
	    return "sa/addInform";  // 跳转到发布通知页面
	}
	@RequestMapping("/addInform")
	@ResponseBody
	@Transactional(rollbackFor = Exception.class)
	public ResultMap addInform(@RequestBody Inform inform) {  // 添加@RequestBody注解
	    try {
	        inform.setCreateTime(new Date());
	        inform.setViewCount(0L);
	        boolean result = informService.add(inform);
	        if (result) {
	            return new ResultMap().success().message("通知发布成功");
	        } else {
	            return new ResultMap().fail().message("通知发布失败");
	        }
	    } catch (Exception e) {
	        logger.error("发布通知失败", e);
	        return new ResultMap().fail().message("发布通知失败: " + e.getMessage());
	    }
	}
	@RequestMapping("/allInforms")
	@Transactional(rollbackFor = Exception.class)
	public String getAllInforms(Model model) {
	    try {
	        List<Inform> informs = informService.getAllInforms();
	        model.addAttribute("informs", informs);
	        return "sa/informList";
	    } catch (Exception e) {
	        logger.error("获取通知列表失败", e);
	        model.addAttribute("error", "获取通知列表失败");
	        return "error";
	    }
	}

	@RequestMapping("/getInformList")
	@ResponseBody
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> getInformList(
	        @RequestParam int page,
	        @RequestParam int limit,
	        @RequestParam(required = false) String search,
	        @RequestParam(defaultValue = "create_time DESC") String orderBy) {
	    
	    List<Inform> data = informService.getInformList(page, limit, search, orderBy);
	    long total = informService.countWithSearch(search);
	    
	    Map<String, Object> result = new HashMap<>();
	    result.put("code", 0);
	    result.put("msg", "success");
	    result.put("data", data);
	    result.put("total", total);
	    result.put("page", page);
	    result.put("limit", limit);
	    
	    return result;
	}
	@RequestMapping("/updateInform")
	@ResponseBody
	@Transactional(rollbackFor = Exception.class)
	public ResultMap updateInform(Inform inform) {
	    try {
	        informService.update(inform);  // 更新通知
	        return new ResultMap().success().message("通知更新成功");
	    } catch (Exception e) {
	        logger.error("更新通知失败", e);
	        return new ResultMap().fail().message("更新通知失败");
	    }
	}
	@RequestMapping("/getInformById")
	@ResponseBody
	@Transactional(rollbackFor = Exception.class)
	public ResultMap getInformById(@RequestParam Long id) {
	    try {
	        Inform inform = informService.getInformById(id);
	        if (inform != null) {
	            return new ResultMap().success().data("inform", inform);
	        } else {
	            return new ResultMap().fail().message("通知不存在");
	        }
	    } catch (Exception e) {
	        logger.error("获取通知详情失败", e);
	        return new ResultMap().fail().message("获取通知详情失败");
	    }
	}
	@RequestMapping("/searchUsersWithRole")
	@ResponseBody
	@Transactional(rollbackFor = Exception.class)
	public Object searchUsersWithRole(
	        @RequestParam(required = false) Long id,
	        @RequestParam(defaultValue = "1") Integer page,
	        @RequestParam(defaultValue = "10") Integer limit) {
	    return userService.searchUsersWithRole(id, null, null, null, page, limit);
	}

	@RequestMapping("/getUserWithRole")
	@ResponseBody
	@Transactional(rollbackFor = Exception.class)
	public UserRoleDTO getUserWithRole(@RequestParam Long userId) {
	    return userService.getUserWithRole(userId);
	}

	// 修改后的getUserById方法
	@RequestMapping("/getUserById")
	@ResponseBody
	@Transactional(rollbackFor = Exception.class)
	public User getUserById(@RequestParam Long userId) {
	    return userService.selectByPrimaryKey(userId);
	}
	/**
	 * 获取用户角色ID
	 */
	@RequestMapping("/getRoleIdByUserId")
	@ResponseBody
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Integer> getRoleIdByUserId(@RequestParam Long userId) {
	    Map<String, Integer> result = new HashMap<>();
	    try {
	        Integer roleId = userRoleService.getRoleIdByUserId(userId.toString());
	        result.put("roleId", roleId != null ? roleId : 0);
	    } catch (Exception e) {
	        logger.error("获取用户角色ID失败", e);
	        result.put("roleId", 0);
	    }
	    return result;
	}
	@PostMapping("/updateUser")
	@ResponseBody
	@Transactional
	public String updateUser(@RequestBody User user) {
	    try {
	        // If password is provided, encrypt it
	        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
	            user.setPassword(Passwords.hash(user.getPassword()));
	        }
	        
	        // Update the user
	        int result = userMapper.updateByPrimaryKeySelective(user);
	        return result > 0 ? "SUCCESS" : "ERROR";
	    } catch (Exception e) {
	        logger.error("更新用户信息失败", e);
	        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
	        return "ERROR";
	    }
	}
	
	@RequestMapping("/updateMedicalStaff")
	@ResponseBody
	@Transactional
	public String updateMedicalStaff(@RequestBody UserRoleDTO userRoleDTO) {
	    try {
	        // Update role
	        userRoleService.updateUserRole(userRoleDTO.getUserId(), userRoleDTO.getRoleId());
	        
	        // If medical staff (role=3), update additional fields
	        if(userRoleDTO.getRoleId() == 3) {
	            User user = new User();
	            user.setId(userRoleDTO.getUserId());
	            user.setQualification(userRoleDTO.getQualification());
	            user.setHospitalName(userRoleDTO.getHospitalName());
	            user.setHospitalAddress(userRoleDTO.getHospitalAddress());
	            user.setDepartment(userRoleDTO.getDepartment());
	            user.setInfo(userRoleDTO.getInfo());
	            userMapper.updateByPrimaryKeySelective(user);
	        }
	        
	        return "SUCCESS";
	    } catch (Exception e) {
	        logger.error("更新医护人员信息失败", e);
	        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
	        return "ERROR";
	    }
	}
	
    @RequestMapping("/updateUserRole")
    @ResponseBody
    @Transactional
    public String updateUserRole(@RequestParam Long userId, @RequestParam Integer roleId) {
        logger.info("尝试更新用户角色 - userId: {}, roleId: {}", userId, roleId);
        try {
            // 先删除用户原有角色
            UserRoleExample example = new UserRoleExample();
            example.createCriteria().andUserIdEqualTo(userId.toString());
            userRoleService.updateUserRole(userId.toString(), roleId);
            int deleted = userRoleMapper.deleteByExample(example);
            logger.info("删除原有角色记录数: {}", deleted);
            
            // 添加新角色
            UserRole userRole = new UserRole();
            userRole.setUserId(userId.toString());
            userRole.setRoleId(roleId);
            int inserted = userRoleMapper.insert(userRole);
            logger.info("插入新角色记录: {}", inserted);
            
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("更新用户角色失败", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR";
        }
    }
    @PostMapping("/resetPassword")
    @ResponseBody
    @Transactional
    public String resetPassword(@RequestParam Long userId, @RequestParam String newPassword) {
        if (newPassword.trim().length() < 12) return "ERROR";
        try {
            logger.info("开始重置密码 - userId: {}", userId);
            
            User user = new User();
            user.setId(userId);
            user.setPassword(Passwords.hash(newPassword));
            
            int result = userMapper.updateByPrimaryKeySelective(user);
            if (result > 0) {
                logger.info("密码重置成功");
                return "SUCCESS";
            } else {
                logger.warn("密码重置失败，未找到用户");
                return "ERROR: 用户不存在";
            }
        } catch (Exception e) {
            logger.error("密码重置失败", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "ERROR: " + e.getMessage();
        }
    }
    
}