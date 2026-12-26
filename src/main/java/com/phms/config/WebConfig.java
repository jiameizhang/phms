package com.phms.config;

import com.phms.filter.TimeFilter;
import com.phms.listener.ListenerTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

/**
 * class name:WebConfig <BR>
 * class description: Web全局配置文件 <BR>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer{
	
	/**
	 * Method name: timeFilter <BR>
	 * Description: 配置过滤器 <BR>
	 * Remark: <BR>
	 * 
	 * @return FilterRegistrationBean<BR>
	 */
	@Bean
	public FilterRegistrationBean<TimeFilter> timeFilter() {
		FilterRegistrationBean<TimeFilter> registrationBean = new FilterRegistrationBean<TimeFilter>();
		TimeFilter timeFilter = new TimeFilter();
		registrationBean.setFilter(timeFilter);

		List<String> urls = new ArrayList<>();
		urls.add("/*");
		registrationBean.setUrlPatterns(urls);

		return registrationBean;
	}

	/**
	 * 
	 * Method name: servletListenerRegistrationBean <BR>
	 * Description: 配置监听器<BR>
	 * Remark: <BR>
	 * 
	 * @return ServletListenerRegistrationBean<ListenerTest><BR>
	 */
	@Bean
	public ServletListenerRegistrationBean<ListenerTest> servletListenerRegistrationBean() {
		return new ServletListenerRegistrationBean<ListenerTest>(new ListenerTest());
	}

	/**
	 * 资源映射路径
	 */
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/avatars/**").addResourceLocations(new java.io.File("runtime/avatars").toURI().toString().replaceAll("/?$", "/"));
	}
}
