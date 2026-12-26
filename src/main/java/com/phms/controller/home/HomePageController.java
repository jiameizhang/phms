package com.phms.controller.home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomePageController {

    @GetMapping("/about")
    public String about() { return "about"; }

    @GetMapping("/service")
    public String service() { return "service"; }

    @GetMapping("/")
    public String homePage() {
        return "home"; // 默认从 /html/home.html 渲染
    }
}
