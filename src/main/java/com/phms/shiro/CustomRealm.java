package com.phms.shiro;

import com.phms.mapper.UserMapper;
import com.phms.mapper.UserRoleMapper;
import com.phms.pojo.User;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.subject.SimplePrincipalCollection;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CustomRealm extends AuthorizingRealm {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final Logger logger = LoggerFactory.getLogger(CustomRealm.class);

    @Autowired
    public CustomRealm(UserMapper userMapper, UserRoleMapper userRoleMapper) {
        setCredentialsMatcher((token, info) -> com.phms.utils.Passwords.matches(
                new String(((UsernamePasswordToken) token).getPassword()), (String) info.getCredentials()));
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
    }

    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        UsernamePasswordToken upToken = (UsernamePasswordToken) token;
        User user = userMapper.getByName(upToken.getUsername());

        if (user == null || user.getPassword() == null) {
            throw new UnknownAccountException("用户名不存在");
        }


        // 登录成功后设置 session 超时时间
        Subject subject = SecurityUtils.getSubject();
        Session session = subject.getSession();
        session.setTimeout(7_200_000); // 2小时

        return new SimpleAuthenticationInfo(user, user.getPassword(), getName());
    }

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        User user = (User) principals.getPrimaryPrincipal();
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
        if (user != null) {
            userRoleMapper.getRoles(user.getId().toString()).forEach(info::addRole);
        }
        return info;
    }

    // 不再使用手动管理 sessionMap
    public void clearUserCache(String username) {
        SimplePrincipalCollection principals = new SimplePrincipalCollection(username, getName());
        super.clearCache(principals);
    }
}