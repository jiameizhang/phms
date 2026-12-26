package com.phms.config;

import com.phms.shiro.CustomRealm;
import com.phms.shiro.CustomRolesAuthorizationFilter;
import org.apache.shiro.cache.MemoryConstrainedCacheManager;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.session.mgt.SessionManager;
import org.apache.shiro.session.mgt.eis.MemorySessionDAO;
import org.apache.shiro.spring.LifecycleBeanPostProcessor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.apache.shiro.web.session.mgt.DefaultWebSessionManager;
import org.springframework.aop.framework.autoproxy.DefaultAdvisorAutoProxyCreator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 权限控制
 */
@Configuration
public class ShiroConfig {

	@Bean
	public static LifecycleBeanPostProcessor getLifecycleBeanPostProcessor() {
		return new LifecycleBeanPostProcessor();
	}

	@Bean
	public static DefaultAdvisorAutoProxyCreator getDefaultAdvisorAutoProxyCreator() {
		DefaultAdvisorAutoProxyCreator defaultAdvisorAutoProxyCreator = new DefaultAdvisorAutoProxyCreator();
		defaultAdvisorAutoProxyCreator.setUsePrefix(true);
		return defaultAdvisorAutoProxyCreator;
	}

	@Bean
	public ShiroFilterFactoryBean shirFilter(SecurityManager securityManager) {
		ShiroFilterFactoryBean shiroFilterFactoryBean = new ShiroFilterFactoryBean();
		shiroFilterFactoryBean.setSecurityManager(securityManager);

		// 自定义拦截器
		Map<String, Filter> filtersMap = new LinkedHashMap<>();
		filtersMap.put("roleOrFilter", new CustomRolesAuthorizationFilter());
		shiroFilterFactoryBean.setFilters(filtersMap);

		// 必须设置 SecurityManager
		// setLoginUrl 如果不设置值，默认会自动寻找Web工程根目录下的"/login.jsp"页面 或 "/login" 映射
		shiroFilterFactoryBean.setLoginUrl("/");

		// 设置无权限时跳转的 url;
		shiroFilterFactoryBean.setUnauthorizedUrl("/notRole");

		/*
		 * anon 表示匿名访问，不需要认证以及授权 authc表示需要认证 没有进行身份认证是不能进行访问的
		 * authc，roles[admin]表示是admin角色的用户才能访问
		 */

		// 设置拦截器
		Map<String, String> filterChainDefinitionMap = new LinkedHashMap<>();
		filterChainDefinitionMap.put("/login", "anon");
		filterChainDefinitionMap.put("/index", "anon");
		filterChainDefinitionMap.put("/home/**", "anon");
        filterChainDefinitionMap.put("/user/notice/getLatestNotices", "anon");
        filterChainDefinitionMap.put("/user/inform/getLatestInforms", "anon");
        filterChainDefinitionMap.put("/user/notice/getNoticeById", "anon");
        filterChainDefinitionMap.put("/user/inform/getInformById", "anon");
        filterChainDefinitionMap.put("/api/ai/ask", "anon");
		filterChainDefinitionMap.put("/open/**", "anon");
		
		
		filterChainDefinitionMap.put("/regist", "anon");
		filterChainDefinitionMap.put("/doRegist", "anon");
		// 静态资源设置为可访问
		filterChainDefinitionMap.put("/css/**", "anon");
		filterChainDefinitionMap.put("/imgs/**", "anon");
		filterChainDefinitionMap.put("/js/**", "anon");
		filterChainDefinitionMap.put("/plug/**", "anon");
		filterChainDefinitionMap.put("/samples/**", "anon");
        //filterChainDefinitionMap.put("/actuator/**", "anon");
        //filterChainDefinitionMap.put("/medic/**", "anon");
		// 其余接口一律拦截
		// 主要这行代码必须放在所有权限设置的最后，不然会导致所有 url 都被拦截
		filterChainDefinitionMap.put("/", "anon");
        filterChainDefinitionMap.put("/about", "anon");
        filterChainDefinitionMap.put("/service", "anon");
        filterChainDefinitionMap.put("/user/apply/del", "authc,roles[超级管理员]");
        filterChainDefinitionMap.put("/user/apply/deldata", "authc,roles[超级管理员]");
        filterChainDefinitionMap.put("/admin/**", "authc,roles[超级管理员]");
        filterChainDefinitionMap.put("/**", "authc");

		shiroFilterFactoryBean.setFilterChainDefinitionMap(filterChainDefinitionMap);
		return shiroFilterFactoryBean;
	}

	@Bean
	public DefaultWebSecurityManager securityManager(CustomRealm customRealm) {
		DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
		// 设置realm.
		securityManager.setRealm(customRealm);
        securityManager.setRememberMeManager(null);
		// 控制多个浏览器只能登陆一个用户
		securityManager.setSessionManager(sessionManager());
		// 控制多个浏览器只能登陆一个用户
		securityManager.setCacheManager(new MemoryConstrainedCacheManager());
		return securityManager;
	}

	@Bean
	public SessionManager sessionManager() {
		DefaultWebSessionManager shiroSessionManager = new DefaultWebSessionManager();
		shiroSessionManager.setSessionDAO(new MemorySessionDAO());
		shiroSessionManager.setSessionValidationSchedulerEnabled(false);
		return shiroSessionManager;
	}

}