package com.phms.controller.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.phms.common.Result;
import com.phms.pojo.Inform;
import com.phms.service.InformService;

@Controller
@RequestMapping("/user/inform")
public class UserInformController {

    @Autowired
    private InformService informService;

    // 获取最新通知
    @RequestMapping("/getLatestInforms")
    @ResponseBody
    public Result<List<Inform>> getLatestInform(@RequestParam("limit") int limit) {
        try {
            List<Inform> informs = informService.getLatestInform(limit);
            return Result.success(informs);
        } catch (Exception e) {
            return Result.fail("获取通知失败");
        }
    }

    // 获取通知详情
    @RequestMapping("/getInformById")
    @ResponseBody
    public Result<Inform> getInformById(@RequestParam("id") Long id) {
        try {
            Inform inform = informService.getById(id);
            informService.view(id); // 增加查看次数
            return Result.success(inform);
        } catch (Exception e) {
            return Result.fail("获取详情失败");
        }
    }
}
