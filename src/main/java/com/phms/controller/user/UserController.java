package com.phms.controller.user;

import com.phms.model.ResultMap;
import com.phms.pojo.User;
import com.phms.service.UserRoleService;
import com.phms.service.UserService;
import com.phms.shiro.CustomRealm;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.apache.shiro.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户控制
 */
@Controller("User")
@RequestMapping("/user")
public class UserController {
    private final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final ResultMap resultMap;
    @Autowired
    private UserService userService;

    @Autowired
    private UserRoleService userRoleService;
    
    @Autowired
    private CustomRealm customRealm;

    @Autowired
    public UserController(ResultMap resultMap, UserService userService) {
        this.resultMap = resultMap;
        this.userService = userService;
    }

    /**
     * 返回有权限信息
     */
    @RequestMapping(value = "/getMessage", method = RequestMethod.GET)
    public ResultMap getMessage() {
        return resultMap.success().message("您拥有用户权限，可以获得该接口的信息！");
    }

    @RequestMapping(value = "/userEdit")
    public String userEdit(Model model) {
        User currentUser = (User) SecurityUtils.getSubject().getPrincipal();
        if (currentUser != null) {
            User user = userService.selectByPrimaryKey(currentUser.getId());
            model.addAttribute("user", user);
            model.addAttribute("isEditMode", false); // 默认查看模式
        }
        return "user/userEdit";
    }

    @RequestMapping(value = "/switchToEdit")
    public String switchToEdit(Model model) {
        User currentUser = (User) SecurityUtils.getSubject().getPrincipal();
        if (currentUser != null) {
            User user = userService.selectByPrimaryKey(currentUser.getId());
            model.addAttribute("user", user);
            model.addAttribute("isEditMode", true); // 切换到编辑模式
        }
        return "user/userEdit";
    }
    /**
     * 更新数据库
     */
    @ResponseBody
    @RequestMapping("/updateUser")
    public String updateUser(User user) {
        User principal = (User) SecurityUtils.getSubject().getPrincipal();
        if (principal == null) return "ERROR";
        User changes = new User();
        changes.setId(principal.getId());
        changes.setPhone(user.getPhone());
        changes.setAddress(user.getAddress());
        changes.setEmail(user.getEmail());
        changes.setAge(user.getAge());
        return userService.updateUser(changes);
    }
    @ResponseBody
    @PostMapping("/uploadAvatar")
    public ResultMap uploadAvatar(@RequestParam("file") MultipartFile file,
                                @RequestParam Long userId,
                                HttpServletRequest request) {
        try {
            User owner = (User) SecurityUtils.getSubject().getPrincipal();
            if (owner == null || !owner.getId().equals(userId)) return resultMap.fail().message("只能更新自己的头像");
            if (file.isEmpty()) {
                return resultMap.fail().message("请选择上传文件");
            }
            if (!file.getContentType().startsWith("image/")) {
                return resultMap.fail().message("只允许上传图片文件");
            }

            // 2. 准备存储目录
            String uploadDir = getUploadDir(request);
            File dir = new File(uploadDir);
            if (!dir.exists() && !dir.mkdirs()) {
                return resultMap.fail().message("创建目录失败");
            }

            // 3. 生成唯一文件名并保存
            String fileName = userId + "_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg";
            String filePath = uploadDir + fileName;
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null) {
                return resultMap.fail().message("无效的图片文件");
            }
            ImageIO.write(image, "jpg", new File(filePath));

            // 4. 更新数据库
            String avatarPath = "/avatars/" + fileName;
            String updateResult = userService.updateUserAvatar(userId, avatarPath);
            if (!"SUCCESS".equals(updateResult)) {
                return resultMap.fail().message(updateResult);
            }

            // 5. 清除Shiro缓存
            User currentUser = userService.selectByPrimaryKey(userId);
            customRealm.clearUserCache(currentUser.getName());

            // 6. 返回带时间戳的URL
            String accessUrl = avatarPath + "?t=" + System.currentTimeMillis();
            return resultMap.success()
                    .message("上传成功")
                    .data("url", accessUrl)
                    .data("result", "success");

        } catch (Exception e) {
            logger.error("头像上传失败", e);
            return resultMap.fail().message("上传失败: " + e.getMessage());
        }
    }

    private String getUploadDir(HttpServletRequest request) {
        return "runtime/avatars/";
    }
}
